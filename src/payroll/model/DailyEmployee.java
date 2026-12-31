package payroll.model;

import payroll.calc.PayRules;

/**
 * An employee paid for each day worked (for example a contractual worker).
 *
 * Polymorphism: computeEarnings() multiplies the daily rate by the days
 * worked, so there is no separate deduction for absences.
 */
public class DailyEmployee extends Employee {

    /** The most days that can be worked in one month. */
    public static final int MAX_DAYS = 31;

    public DailyEmployee(String employeeNo, String firstName, String lastName, double dailyRate) {
        super(employeeNo, firstName, lastName, dailyRate);
    }

    @Override
    public EmployeeType getType() {
        return EmployeeType.DAILY;
    }

    @Override
    public double getHourlyEquivalent(PayRules rules) {
        return getRate() / PayRules.HOURS_PER_DAY;
    }

    @Override
    public Earnings computeEarnings(WorkRecord work, PayRules rules) {
        double basic = getRate() * work.getUnits();
        double overtimeRate = getHourlyEquivalent(rules) * rules.getOvertimeMultiplier();
        double overtime = overtimeRate * work.getOvertimeHours();
        return new Earnings(basic, overtime, 0);
    }

    @Override
    public String checkWork(WorkRecord work, PayRules rules) {
        if (work.getUnits() <= 0) {
            return "Enter the number of days worked (more than zero).";
        }
        if (work.getUnits() > MAX_DAYS) {
            return "Days worked cannot be more than " + MAX_DAYS + " in one month.";
        }
        return null;
    }
}
