package payroll.calc;

import payroll.model.Earnings;

/**
 * Pag-IBIG Fund (HDMF) contribution.
 *
 * The employee pays 2% of the pay, or 1% if the pay is P1,500 or less. Only
 * pay up to the Maximum Fund Salary counts, so with the P10,000 maximum the
 * most anyone pays is P200 a month. It is based on the regular pay (no overtime).
 */
public class PagIbigContribution extends Contribution {

    public PagIbigContribution() {
        super("Pag-IBIG");
    }

    @Override
    public double employeeShare(Earnings pay, PayRules rules) {
        double monthlyPay = pay.getRegularPay();
        double rate = monthlyPay <= PayRules.PAGIBIG_LOW_PAY_LIMIT ? PayRules.PAGIBIG_LOW_RATE : rules.getPagIbigRate();
        double base = Math.min(monthlyPay, rules.getPagIbigMaxSalary());
        return Money.round(base * rate);
    }
}
