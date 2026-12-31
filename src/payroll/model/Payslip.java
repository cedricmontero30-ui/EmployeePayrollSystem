package payroll.model;

import java.time.LocalDateTime;

import payroll.calc.Money;

/**
 * One employee's pay for one month, as saved in the payroll records.
 *
 * The employee's name, position and rate are copied into the payslip when it
 * is made. That way an old payslip still shows what was true at the time,
 * even if the employee's rate or position changes later.
 */
public class Payslip {

    private int id;
    private final int employeeId;
    private final String employeeNo;
    private final String employeeName;
    private final EmployeeType payType;
    private final String position;
    private final String department;
    private final double rate;
    private final PayPeriod period;
    private final WorkRecord work;
    private final Earnings earnings;
    private final StatutoryDeductions deductions;
    private LocalDateTime createdAt;

    public Payslip(int employeeId, String employeeNo, String employeeName, EmployeeType payType,
                   String position, String department, double rate, PayPeriod period,
                   WorkRecord work, Earnings earnings, StatutoryDeductions deductions) {
        this.employeeId = employeeId;
        this.employeeNo = employeeNo;
        this.employeeName = employeeName;
        this.payType = payType;
        this.position = position;
        this.department = department;
        this.rate = rate;
        this.period = period;
        this.work = work;
        this.earnings = earnings;
        this.deductions = deductions;
        this.createdAt = LocalDateTime.now();
    }

    /** Makes the payslip for an employee, copying the details that appear on the slip. */
    public static Payslip forEmployee(Employee e, PayPeriod period, WorkRecord work,
                                      Earnings earnings, StatutoryDeductions deductions) {
        return new Payslip(e.getId(), e.getEmployeeNo(), e.getFullName(), e.getType(),
            e.getPosition(), e.getDepartment(), e.getRate(), period, work, earnings, deductions);
    }

    // ---- Amounts worked out from the parts ----

    public double getGrossPay() {
        return earnings.getGrossPay();
    }

    /** Statutory deductions plus other deductions such as loans. */
    public double getTotalDeductions() {
        return Money.round(deductions.getTotal() + work.getOtherDeductions());
    }

    /** What the employee takes home: gross - deductions + non-taxable allowance. */
    public double getNetPay() {
        return Money.round(getGrossPay() - getTotalDeductions() + work.getAllowance());
    }

    // ---- Getters ----

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeNo() {
        return employeeNo;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public EmployeeType getPayType() {
        return payType;
    }

    public String getPosition() {
        return position;
    }

    public String getDepartment() {
        return department;
    }

    public double getRate() {
        return rate;
    }

    public PayPeriod getPeriod() {
        return period;
    }

    public WorkRecord getWork() {
        return work;
    }

    public Earnings getEarnings() {
        return earnings;
    }

    public StatutoryDeductions getDeductions() {
        return deductions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
