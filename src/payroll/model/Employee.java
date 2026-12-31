package payroll.model;

import java.time.LocalDate;

import payroll.calc.PayRules;

/**
 * An employee on the payroll.
 *
 * Abstraction: Employee is abstract. How the pay is worked out is left to the
 * three subclasses (MonthlyEmployee, DailyEmployee and HourlyEmployee).
 * Inheritance: it extends Person and implements Payable.
 * Encapsulation: every field is private and each setter checks its value,
 * so an Employee object can never hold, for example, a negative rate.
 */
public abstract class Employee extends Person implements Payable {

    /** The highest rate accepted, to catch typing mistakes such as an extra zero. */
    public static final double MAX_RATE = 1_000_000;

    private int id;
    private String employeeNo;
    private String position;
    private String department;
    private double rate;
    private LocalDate dateHired;
    private boolean active = true;

    protected Employee(String employeeNo, String firstName, String lastName, double rate) {
        super(firstName, lastName);
        this.employeeNo = employeeNo;
        setRate(rate);
        this.position = "";
        this.department = "";
        this.dateHired = LocalDate.now();
    }

    /**
     * Makes the right kind of employee for a pay type. This is used when an
     * employee is read from the database or entered in the form.
     */
    public static Employee create(EmployeeType type, String employeeNo, String firstName,
                                  String lastName, double rate) {
        switch (type) {
            case DAILY:
                return new DailyEmployee(employeeNo, firstName, lastName, rate);
            case HOURLY:
                return new HourlyEmployee(employeeNo, firstName, lastName, rate);
            case MONTHLY:
            default:
                return new MonthlyEmployee(employeeNo, firstName, lastName, rate);
        }
    }

    /** The pay type of this employee. Each subclass returns its own. */
    public abstract EmployeeType getType();

    /** The pay for one hour of overtime, before the overtime premium is added. */
    public abstract double getHourlyEquivalent(PayRules rules);

    // ---- Getters and setters (encapsulation) ----

    /** Database id; 0 until the employee is saved. */
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /** The company number shown on payslips, for example "EMP-0007". */
    public String getEmployeeNo() {
        return employeeNo;
    }

    public void setEmployeeNo(String employeeNo) {
        this.employeeNo = employeeNo;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position == null ? "" : position.trim();
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department == null ? "" : department.trim();
    }

    /** The monthly salary, daily rate or hourly rate, depending on the pay type. */
    public double getRate() {
        return rate;
    }

    public void setRate(double rate) {
        if (rate <= 0) {
            throw new IllegalArgumentException("The rate must be more than zero.");
        }
        if (rate > MAX_RATE) {
            throw new IllegalArgumentException("The rate is too large. Check the amount.");
        }
        this.rate = rate;
    }

    public LocalDate getDateHired() {
        return dateHired;
    }

    public void setDateHired(LocalDate dateHired) {
        if (dateHired == null) {
            throw new IllegalArgumentException("Date hired is required.");
        }
        if (dateHired.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date hired cannot be in the future.");
        }
        this.dateHired = dateHired;
    }

    /** Inactive employees stay in the records but are left out of new payroll runs. */
    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String getRoleLabel() {
        return "Employee";
    }

    /** Shown in the employee drop-down list, for example "EMP-0001 - Maria Santos". */
    @Override
    public String toString() {
        return employeeNo + " - " + getFullName();
    }
}
