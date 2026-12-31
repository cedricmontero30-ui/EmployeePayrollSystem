package payroll.model;

/**
 * What the payroll officer enters for one employee for one pay period.
 * The meaning of "units" depends on the employee type: days absent for a
 * monthly-paid employee, days worked for a daily-paid employee and hours
 * worked for a part-timer.
 *
 * The values cannot change after the record is made (all fields are final).
 */
public final class WorkRecord {

    private final double units;
    private final double overtimeHours;
    private final double allowance;
    private final double otherDeductions;

    public WorkRecord(double units, double overtimeHours, double allowance, double otherDeductions) {
        this.units = units;
        this.overtimeHours = overtimeHours;
        this.allowance = allowance;
        this.otherDeductions = otherDeductions;
    }

    public double getUnits() {
        return units;
    }

    public double getOvertimeHours() {
        return overtimeHours;
    }

    /** Non-taxable allowance (for example rice or transportation), added after tax. */
    public double getAllowance() {
        return allowance;
    }

    /** Deductions such as a cash advance or loan payment, taken after tax. */
    public double getOtherDeductions() {
        return otherDeductions;
    }
}
