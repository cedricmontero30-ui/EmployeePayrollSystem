package payroll.calc;

import payroll.model.Earnings;

/**
 * Social Security System contribution.
 *
 * SSS does not use the exact pay. It uses a Monthly Salary Credit (MSC) in
 * steps of P500: pay below P5,250 gets the P5,000 credit, P5,250 to
 * P5,749.99 gets P5,500, and so on up to the P35,000 maximum.
 * SSS counts all compensation, so it is based on the gross pay (with overtime).
 */
public class SssContribution extends Contribution {

    /** The size of each step in the SSS table. */
    public static final double CREDIT_STEP = 500;

    public SssContribution() {
        super("SSS");
    }

    /** The Monthly Salary Credit for a month's pay. */
    public double salaryCredit(double monthlyPay, PayRules rules) {
        // Adding half a step and rounding down picks the nearest P500 step,
        // matching the ranges in the SSS table (for example 5,250 -> 5,500).
        double credit = Math.floor((monthlyPay + CREDIT_STEP / 2) / CREDIT_STEP) * CREDIT_STEP;
        return clamp(credit, rules.getSssMinCredit(), rules.getSssMaxCredit());
    }

    @Override
    public double employeeShare(Earnings pay, PayRules rules) {
        return Money.round(salaryCredit(pay.getGrossPay(), rules) * rules.getSssEmployeeRate());
    }
}
