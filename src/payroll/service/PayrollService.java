package payroll.service;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import payroll.calc.Money;
import payroll.calc.PayRules;
import payroll.calc.PayrollCalculator;
import payroll.data.AccountDao;
import payroll.data.Database;
import payroll.data.EmployeeDao;
import payroll.data.PayslipDao;
import payroll.data.SettingsDao;
import payroll.model.Employee;
import payroll.model.EmployeeType;
import payroll.model.PayPeriod;
import payroll.model.PayrollAdmin;
import payroll.model.Payslip;
import payroll.model.Person;
import payroll.model.WorkRecord;
import payroll.util.CsvWriter;
import payroll.util.PasswordHasher;
import payroll.util.ValidationException;
import payroll.util.Validator;

/**
 * Everything the windows can do, in one place.
 *
 * The windows never talk to the database directly: they call this class,
 * which checks the business rules and then uses the DAO classes. Keeping the
 * rules here means the same check applies no matter which window asks.
 */
public class PayrollService implements AutoCloseable {

    private final Database db;
    private final EmployeeDao employees;
    private final PayslipDao payslips;
    private final AccountDao accounts;
    private final SettingsDao settings;
    private PayRules rules;
    private PayrollCalculator calculator;

    public PayrollService(Database db) throws PayrollException {
        this.db = db;
        this.employees = new EmployeeDao(db);
        this.payslips = new PayslipDao(db);
        this.accounts = new AccountDao(db);
        this.settings = new SettingsDao(db);
        try {
            this.rules = settings.load();
            this.calculator = new PayrollCalculator(rules);
            // A brand-new database has no accounts: fill it with the sample company.
            if (accounts.count() == 0) {
                db.transaction(() -> {
                    SampleData.load(employees, payslips, accounts, calculator);
                    return null;
                });
            }
        } catch (SQLException e) {
            throw failed("open the payroll database", e);
        }
    }

    /** Opens the database in its usual place (database/payroll.db). */
    public static PayrollService open() throws PayrollException {
        try {
            return new PayrollService(new Database(Database.defaultFile()));
        } catch (SQLException e) {
            throw failed("open the payroll database", e);
        }
    }

    public Database getDatabase() {
        return db;
    }

    // =====================================================================
    // Signing in
    // =====================================================================

    /**
     * Checks a username and password.
     *
     * @return a PayrollAdmin or an Employee, depending on the account
     *         (polymorphism: the caller receives a Person either way)
     */
    public Person signIn(String username, char[] password) throws PayrollException {
        if (username == null || username.trim().isEmpty()) {
            throw new PayrollException("Please enter your username.");
        }
        if (password == null || password.length == 0) {
            throw new PayrollException("Please enter your password.");
        }
        try {
            AccountDao.Account account = accounts.find(username);
            if (account == null) {
                // An employee who is on the payroll but has not registered yet.
                Employee e = employees.findByNumber(username);
                if (e != null) {
                    throw new PayrollException(e.getEmployeeNo() + " has no account yet."
                        + " Press \"Create an account\" to register.");
                }
            }
            // The same message for a wrong username and a wrong password, so
            // nobody can find out which usernames exist.
            if (account == null || !PasswordHasher.verify(new String(password), account.getPasswordHash())) {
                throw new PayrollException("Wrong username or password.");
            }
            if (AccountDao.ADMIN.equals(account.getRole())) {
                return new PayrollAdmin(account.getUsername(), account.getFirstName(), account.getLastName());
            }
            Employee employee = employees.findById(account.getEmployeeId());
            if (employee == null) {
                throw new PayrollException("This account is no longer linked to an employee.");
            }
            if (!employee.isActive()) {
                throw new PayrollException("This employee account is inactive. Please see the payroll officer.");
            }
            return employee;
        } catch (SQLException e) {
            throw failed("check the sign-in", e);
        }
    }

    /**
     * Creates the sign-in account of an employee who is already on the payroll.
     * The employee proves who they are with their employee number, last name
     * and date hired; the username of the account is the employee number.
     * Only employees added by the payroll officer can register, so nobody can
     * put themselves on the payroll.
     *
     * @return the employee, so the sign-in window can fill in the username
     */
    public Employee registerEmployee(String employeeNo, String lastName, LocalDate dateHired,
                                     char[] password, char[] repeat)
            throws PayrollException, ValidationException {
        String newPassword = Validator.newPassword(password, repeat);
        try {
            Employee e = employees.findByNumber(employeeNo);
            // One message for every mismatch, so the form cannot be used to
            // guess other employees' details one field at a time.
            if (e == null || !e.getLastName().equalsIgnoreCase(lastName.trim())
                    || !e.getDateHired().equals(dateHired)) {
                throw new PayrollException("No employee matches that employee number,"
                    + " last name and date hired. Please check them, or ask the payroll"
                    + " officer.");
            }
            if (!e.isActive()) {
                throw new PayrollException(e.getEmployeeNo() + " is inactive and cannot"
                    + " register. Please see the payroll officer.");
            }
            if (accounts.existsForEmployee(e.getId())) {
                throw new PayrollException(e.getEmployeeNo() + " already has an account."
                    + " Sign in, or ask the payroll officer to reset it if you forgot the"
                    + " password.");
            }
            String hash = PasswordHasher.hash(newPassword);
            accounts.insertEmployee(e.getEmployeeNo(), hash, e.getId());
            return e;
        } catch (SQLException ex) {
            throw failed("create the account", ex);
        }
    }

    /** The ids of the employees who have registered an account. */
    public Set<Integer> registeredEmployeeIds() throws PayrollException {
        try {
            return accounts.registeredEmployeeIds();
        } catch (SQLException e) {
            throw failed("load the accounts", e);
        }
    }

    /**
     * Deletes an employee's account (for example after a forgotten password).
     * The employee record and payslips stay; the employee registers again.
     */
    public void resetAccount(Employee e) throws PayrollException {
        try {
            if (accounts.deleteForEmployee(e.getId()) == 0) {
                throw new PayrollException(e.getFullName() + " has not registered an account yet.");
            }
        } catch (SQLException ex) {
            throw failed("reset the account", ex);
        }
    }

    /** The username of a signed-in person: the admin's username, or the employee number. */
    public static String usernameOf(Person person) {
        if (person instanceof PayrollAdmin) {
            return ((PayrollAdmin) person).getUsername();
        }
        return ((Employee) person).getEmployeeNo();
    }

    /** Changes a password after checking the current one. */
    public void changePassword(Person person, char[] current, char[] next, char[] repeat)
            throws PayrollException, ValidationException {
        String newPassword = Validator.newPassword(next, repeat);
        try {
            AccountDao.Account account = accounts.find(usernameOf(person));
            if (account == null || !PasswordHasher.verify(new String(current), account.getPasswordHash())) {
                throw new ValidationException("The current password is not correct.");
            }
            accounts.updatePassword(account.getId(), PasswordHasher.hash(newPassword));
        } catch (SQLException e) {
            throw failed("change the password", e);
        }
    }

    // =====================================================================
    // Employees (CRUD)
    // =====================================================================

    public List<Employee> findEmployees(String search, EmployeeType type, boolean activeOnly)
            throws PayrollException {
        try {
            return employees.find(search, type, activeOnly);
        } catch (SQLException e) {
            throw failed("load the employees", e);
        }
    }

    public List<Employee> activeEmployees() throws PayrollException {
        return findEmployees("", null, true);
    }

    public Employee findEmployee(int id) throws PayrollException {
        try {
            return employees.findById(id);
        } catch (SQLException e) {
            throw failed("load the employee", e);
        }
    }

    public String nextEmployeeNo() throws PayrollException {
        try {
            return employees.nextEmployeeNo();
        } catch (SQLException e) {
            throw failed("make the next employee number", e);
        }
    }

    public List<String> departments() throws PayrollException {
        try {
            return employees.departments();
        } catch (SQLException e) {
            throw failed("load the departments", e);
        }
    }

    /**
     * Saves a new employee with the next employee number. The employee then
     * creates their own sign-in account with registerEmployee().
     */
    public void addEmployee(Employee e) throws PayrollException {
        try {
            e.setEmployeeNo(employees.nextEmployeeNo());
            employees.insert(e);
        } catch (SQLException ex) {
            throw failed("save the new employee", ex);
        }
    }

    public void updateEmployee(Employee e) throws PayrollException {
        try {
            employees.update(e);
        } catch (SQLException ex) {
            throw failed("save the changes", ex);
        }
    }

    /**
     * Deletes an employee who has no payslips. Employees with payslips are
     * kept, because deleting them would remove payroll history; they should
     * be set to Inactive instead.
     */
    public void deleteEmployee(Employee e) throws PayrollException {
        try {
            int count = payslips.countForEmployee(e.getId());
            if (count > 0) {
                String slips = count == 1 ? " payslip" : " payslips";
                throw new PayrollException(e.getFullName() + " has " + count + slips
                    + " in the records, so the employee cannot be deleted.\n"
                    + "To stop paying this employee, edit the record and set Status"
                    + " to Inactive.");
            }
            employees.delete(e.getId());
        } catch (SQLException ex) {
            throw failed("delete the employee", ex);
        }
    }

    // =====================================================================
    // Running the payroll
    // =====================================================================

    /** Works out a payslip without saving it, so it can be checked first. */
    public Payslip preview(Employee employee, WorkRecord work, PayPeriod period) throws PayrollException {
        checkPeriod(employee, period);
        try {
            return calculator.compute(employee, work, period);
        } catch (IllegalArgumentException e) {
            throw new PayrollException(e.getMessage());
        }
    }

    /** The saved payslip of an employee for a month, or null. */
    public Payslip existingPayslip(Employee employee, PayPeriod period) throws PayrollException {
        try {
            return payslips.findFor(employee.getId(), period);
        } catch (SQLException e) {
            throw failed("look for an existing payslip", e);
        }
    }

    /**
     * Saves a payslip. Only one payslip per employee per month is allowed:
     * if one already exists it is replaced only when replaceExisting is true.
     */
    public void savePayslip(Payslip slip, boolean replaceExisting) throws PayrollException {
        try {
            db.transaction(() -> {
                Payslip old = payslips.findFor(slip.getEmployeeId(), slip.getPeriod());
                if (old != null) {
                    if (!replaceExisting) {
                        throw new IllegalStateException(slip.getEmployeeName() + " already has"
                            + " a payslip for " + slip.getPeriod().getLabel() + ".");
                    }
                    payslips.delete(old.getId());
                }
                payslips.insert(slip);
                return null;
            });
        } catch (IllegalStateException e) {
            throw new PayrollException(e.getMessage());
        } catch (SQLException e) {
            throw failed("save the payslip", e);
        }
    }

    /** Active employees who have no payslip yet for the month. */
    public List<Employee> unpaidEmployees(PayPeriod period) throws PayrollException {
        List<Employee> unpaid = new ArrayList<>();
        for (Employee e : activeEmployees()) {
            if (existingPayslip(e, period) == null && !hiredAfter(e, period)) {
                unpaid.add(e);
            }
        }
        return unpaid;
    }

    /** A payroll month cannot be in the future or before the employee was hired. */
    private static void checkPeriod(Employee employee, PayPeriod period) throws PayrollException {
        if (period.compareTo(PayPeriod.current()) > 0) {
            throw new PayrollException("Payroll cannot be run for " + period.getLabel()
                + " because that month has not started yet.");
        }
        if (hiredAfter(employee, period)) {
            throw new PayrollException(employee.getFullName() + " was hired on " + employee.getDateHired()
                + ", so there is no pay for " + period.getLabel() + ".");
        }
    }

    private static boolean hiredAfter(Employee e, PayPeriod period) {
        LocalDate hired = e.getDateHired();
        return new PayPeriod(hired.getYear(), hired.getMonthValue()).compareTo(period) > 0;
    }

    // =====================================================================
    // Payroll records
    // =====================================================================

    public List<Payslip> findPayslips(PayPeriod period, String search) throws PayrollException {
        try {
            return payslips.find(period, search);
        } catch (SQLException e) {
            throw failed("load the payroll records", e);
        }
    }

    public List<Payslip> payslipsOf(Employee employee) throws PayrollException {
        try {
            return payslips.findByEmployee(employee.getId());
        } catch (SQLException e) {
            throw failed("load the payslips", e);
        }
    }

    public List<Payslip> latestPayslips(int limit) throws PayrollException {
        try {
            return payslips.latest(limit);
        } catch (SQLException e) {
            throw failed("load the latest payslips", e);
        }
    }

    public List<PayPeriod> payrollMonths() throws PayrollException {
        try {
            return payslips.periods();
        } catch (SQLException e) {
            throw failed("load the payroll months", e);
        }
    }

    public void deletePayslip(Payslip slip) throws PayrollException {
        try {
            payslips.delete(slip.getId());
        } catch (SQLException e) {
            throw failed("delete the payslip", e);
        }
    }

    /** Totals for the last few months up to and including the given month, oldest first. */
    public List<PayslipDao.MonthTotal> monthTotals(PayPeriod last, int months) throws PayrollException {
        List<PayPeriod> list = new ArrayList<>();
        int year = last.getYear();
        int month = last.getMonth();
        for (int i = 0; i < months; i++) {
            list.add(0, new PayPeriod(year, month));
            month--;
            if (month == 0) {
                month = 12;
                year--;
            }
        }
        try {
            return payslips.totals(list);
        } catch (SQLException e) {
            throw failed("add up the payroll", e);
        }
    }

    public int countActiveEmployees() throws PayrollException {
        try {
            return employees.countActive();
        } catch (SQLException e) {
            throw failed("count the employees", e);
        }
    }

    /** Writes the payslips to a CSV file that opens in Excel. */
    public void exportCsv(List<Payslip> list, File file) throws PayrollException {
        String[] header = {"Month", "Employee No", "Employee", "Department", "Pay type", "Basic pay",
            "Overtime pay", "Absences", "Gross pay", "SSS", "PhilHealth", "Pag-IBIG", "Withholding tax",
            "Other deductions", "Allowance", "Net pay"};
        List<String[]> rows = new ArrayList<>();
        for (Payslip p : list) {
            rows.add(new String[] {
                p.getPeriod().getLabel(), p.getEmployeeNo(), p.getEmployeeName(), p.getDepartment(),
                p.getPayType().getLabel(), plain(p.getEarnings().getBasicPay()),
                plain(p.getEarnings().getOvertimePay()), plain(p.getEarnings().getAbsenceDeduction()),
                plain(p.getGrossPay()), plain(p.getDeductions().getSss()), plain(p.getDeductions().getPhilHealth()),
                plain(p.getDeductions().getPagIbig()), plain(p.getDeductions().getWithholdingTax()),
                plain(p.getWork().getOtherDeductions()), plain(p.getWork().getAllowance()), plain(p.getNetPay()),
            });
        }
        try {
            CsvWriter.write(file, header, rows);
        } catch (IOException e) {
            throw new PayrollException("Could not write " + file.getName() + ": " + e.getMessage(), e);
        }
    }

    /** Numbers in the CSV have no peso sign or commas, so Excel reads them as numbers. */
    private static String plain(double amount) {
        return String.format(java.util.Locale.US, "%.2f", Money.round(amount));
    }

    // =====================================================================
    // Settings
    // =====================================================================

    /** A copy of the current rules, safe to edit in a form. */
    public PayRules getRules() {
        return rules.copy();
    }

    public PayrollCalculator getCalculator() {
        return calculator;
    }

    public void saveRules(PayRules newRules) throws PayrollException {
        try {
            settings.save(newRules);
            this.rules = newRules.copy();
            this.calculator = new PayrollCalculator(this.rules);
        } catch (SQLException e) {
            throw failed("save the settings", e);
        }
    }

    // =====================================================================

    /** Turns a database error into a message the user can read. */
    private static PayrollException failed(String action, SQLException e) {
        return new PayrollException("Could not " + action + ".\nDatabase message: " + e.getMessage(), e);
    }

    @Override
    public void close() {
        try {
            db.close();
        } catch (SQLException e) {
            // Closing at exit: nothing else to do.
        }
    }
}
