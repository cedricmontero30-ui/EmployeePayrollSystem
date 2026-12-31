package payroll.model;

import payroll.calc.PayRules;

/**
 * A part-time employee paid by the hour.
 *
 * Polymorphism: computeEarnings() multiplies the hourly rate by the hours
 * worked, and overtime is paid on top of that hourly rate.
 */
public class HourlyEmployee extends Employee {

    /** The most regular hours accepted in one month (31 days x 8 hours). */
    public static final int MAX_HOURS = 248;

    public HourlyEmployee(String employeeNo, String firstName, String lastName, double hourlyRate) {
        super(employeeNo, firstName, lastName, hourlyRate);
    }

    @Override
    public EmployeeType getType() {
        return EmployeeType.HOURLY;
    }

    @Override
    public double getHourlyEquivalent(PayRules rules) {
        return getRate();
    }

    @Override
    public Earnings computeEarnings(WorkRecord work, PayRules rules) {
        double basic = getRate() * work.getUnits();
        double overtime = getRate() * rules.getOvertimeMultiplier() * work.getOvertimeHours();
        return new Earnings(basic, overtime, 0);
    }

    @Override
    public String checkWork(WorkRecord work, PayRules rules) {
        if (work.getUnits() <= 0) {
            return "Enter the number of hours worked (more than zero).";
        }
        if (work.getUnits() > MAX_HOURS) {
            return "Hours worked cannot be more than " + MAX_HOURS + " in one month.";
        }
        return null;
    }
}
