package payroll.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

import payroll.calc.PayrollCalculator;
import payroll.data.AccountDao;
import payroll.data.EmployeeDao;
import payroll.data.PayslipDao;
import payroll.model.Employee;
import payroll.model.EmployeeType;
import payroll.model.PayPeriod;
import payroll.model.Payslip;
import payroll.model.WorkRecord;
import payroll.util.PasswordHasher;

/**
 * A small sample company that fills a brand-new database, so the program
 * has something to show the first time it runs: the administrator account,
 * eight employees (six with accounts) and their payslips from September to
 * December 2026.
 */
final class SampleData {

    /** The administrator's sign-in. */
    static final String ADMIN_USERNAME = "admin";
    static final String ADMIN_PASSWORD = "admin123";

    /** The password of the sample employees who have already registered. */
    static final String EMPLOYEE_PASSWORD = "welcome123";

    /**
     * EMP-0001 to EMP-0006 have registered accounts; EMP-0007 and EMP-0008
     * have not, so registering can be shown in a demonstration.
     */
    static final int REGISTERED = 6;

    private SampleData() {
        // Only static methods: no objects of this class.
    }

    /** First name, last name, pay type, rate, position, department, date hired. */
    private static final Object[][] EMPLOYEES = {
        {"Maria", "Santos", EmployeeType.MONTHLY, 28000.0, "HR Officer", "Human Resources", "2021-06-01"},
        {"Jose", "Dela Cruz", EmployeeType.MONTHLY, 35000.0, "Accountant", "Finance", "2020-03-16"},
        {"Angelica", "Reyes", EmployeeType.MONTHLY, 45000.0, "Sales Supervisor", "Sales", "2019-08-05"},
        {"Mark", "Villanueva", EmployeeType.DAILY, 650.0, "Warehouse Staff", "Operations", "2023-01-09"},
        {"Liza", "Bautista", EmployeeType.DAILY, 700.0, "Delivery Driver", "Operations", "2022-11-14"},
        {"Paolo", "Garcia", EmployeeType.HOURLY, 180.0, "IT Support (part-time)", "IT", "2024-07-01"},
        {"Kristine", "Mendoza", EmployeeType.HOURLY, 95.0, "Cashier (part-time)", "Sales", "2025-02-03"},
        {"Ramon", "Torres", EmployeeType.MONTHLY, 85000.0, "Operations Manager", "Operations", "2018-01-15"},
    };

    /**
     * What was entered each month, per employee: {days absent or days/hours
     * worked, overtime hours, allowance, other deductions}. Four months:
     * September, October, November and December 2026. A null means that
     * month has not been run yet (left for the demonstration).
     */
    private static final double[][][] WORK = {
        {{0, 4, 1500, 0}, {1, 0, 1500, 0}, {0, 6, 1500, 500}, {0, 2, 1500, 0}},
        {{0, 0, 1500, 0}, {0, 3, 1500, 1000}, {2, 0, 1500, 1000}, {0, 5, 1500, 1000}},
        {{0, 8, 2000, 0}, {0, 4, 2000, 0}, {1, 6, 2000, 0}, {0, 10, 2000, 0}},
        {{22, 6, 500, 0}, {24, 8, 500, 300}, {21, 0, 500, 0}, {23, 12, 500, 0}},
        {{23, 4, 500, 0}, {22, 0, 500, 0}, {24, 6, 500, 500}, {20, 2, 500, 0}},
        {{80, 0, 0, 0}, {96, 4, 0, 0}, {72, 0, 0, 0}, null},
        {{64, 0, 0, 0}, {60, 0, 0, 0}, {88, 2, 0, 0}, null},
        {{0, 0, 3000, 0}, {0, 0, 3000, 0}, {0, 0, 3000, 2500}, null},
    };

    static void load(EmployeeDao employees, PayslipDao payslips, AccountDao accounts,
                     PayrollCalculator calculator) throws SQLException {
        accounts.insertAdmin(ADMIN_USERNAME, PasswordHasher.hash(ADMIN_PASSWORD), "Payroll", "Officer");

        for (int i = 0; i < EMPLOYEES.length; i++) {
            Object[] row = EMPLOYEES[i];
            Employee e = Employee.create((EmployeeType) row[2], String.format("EMP-%04d", i + 1),
                (String) row[0], (String) row[1], (Double) row[3]);
            e.setPosition((String) row[4]);
            e.setDepartment((String) row[5]);
            e.setDateHired(LocalDate.parse((String) row[6]));
            employees.insert(e);
            if (i < REGISTERED) {
                accounts.insertEmployee(e.getEmployeeNo(), PasswordHasher.hash(EMPLOYEE_PASSWORD), e.getId());
            }

            for (int m = 0; m < WORK[i].length; m++) {
                double[] w = WORK[i][m];
                if (w == null) {
                    continue;
                }
                PayPeriod period = new PayPeriod(2026, 9 + m);
                Payslip slip = calculator.compute(e, new WorkRecord(w[0], w[1], w[2], w[3]), period);
                // Each month's payroll was run on the 28th, in the afternoon.
                slip.setCreatedAt(LocalDateTime.of(2026, 9 + m, 28, 14, 30 + i, 0));
                payslips.insert(slip);
            }
        }
    }
}
