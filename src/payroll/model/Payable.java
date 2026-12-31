package payroll.model;

import payroll.calc.PayRules;

/**
 * Something the payroll can compute earnings for.
 *
 * Abstraction: the payroll calculator only depends on this interface. It
 * does not need to know whether it is paying a monthly, daily or hourly
 * employee.
 */
public interface Payable {

    /**
     * The earnings for one pay period, from what was entered for that period.
     *
     * @param work  the days or hours, overtime and adjustments for the period
     * @param rules the current pay rules (working days, overtime premium)
     */
    Earnings computeEarnings(WorkRecord work, PayRules rules);

    /**
     * Checks that what was entered makes sense for this kind of employee.
     * Returns an error message, or null when the entry is valid.
     */
    String checkWork(WorkRecord work, PayRules rules);
}
