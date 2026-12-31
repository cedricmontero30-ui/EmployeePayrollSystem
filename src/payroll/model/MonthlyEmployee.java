package payroll.model;

import payroll.calc.PayRules;

/**
 * A regular employee paid a fixed monthly salary.
 *
 * Polymorphism: computeEarnings() starts from the full monthly salary and
 * takes off a day's pay for each day absent.
 */
public class MonthlyEmployee extends Employee {

    public MonthlyEmployee(String employeeNo, String firstName, String lastName, double monthlySalary) {
        super(employeeNo, firstName, lastName, monthlySalary);
    }

    @Override
    public EmployeeType getType() {
        return EmployeeType.MONTHLY;
    }

    /** Monthly salary divided by the working days in a month. */
    public double getDailyRate(PayRules rules) {
        return getRate() / rules.getWorkingDaysPerMonth();
    }

    @Override
    public double getHourlyEquivalent(PayRules rules) {
        return getDailyRate(rules) / PayRules.HOURS_PER_DAY;
    }

    @Override
    public Earnings computeEarnings(WorkRecord work, PayRules rules) {
        double basic = getRate();
        // Each day absent costs one day's pay.
        double absences = getDailyRate(rules) * work.getUnits();
        double overtimeRate = getHourlyEquivalent(rules) * rules.getOvertimeMultiplier();
        double overtime = overtimeRate * work.getOvertimeHours();
        return new Earnings(basic, overtime, absences);
    }

    @Override
    public String checkWork(WorkRecord work, PayRules rules) {
        if (work.getUnits() > rules.getWorkingDaysPerMonth()) {
            return "Days absent cannot be more than the " + rules.getWorkingDaysPerMonth()
                + " working days in a month.";
        }
        return null;
    }
}
