package payroll.calc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import payroll.model.Earnings;
import payroll.model.Employee;
import payroll.model.PayPeriod;
import payroll.model.Payslip;
import payroll.model.StatutoryDeductions;
import payroll.model.WorkRecord;

/**
 * Works out a complete payslip:
 *
 *   1. Earnings     - from the employee object (each pay type does it its own way)
 *   2. Contributions - SSS, PhilHealth and Pag-IBIG
 *   3. Taxable pay  - gross pay minus the three contributions
 *   4. Tax          - from the BIR withholding tax table
 *   5. Net pay      - gross - contributions - tax - other deductions + allowance
 */
public class PayrollCalculator {

    private final PayRules rules;
    private final SssContribution sss = new SssContribution();
    private final PhilHealthContribution philHealth = new PhilHealthContribution();
    private final PagIbigContribution pagIbig = new PagIbigContribution();
    private final WithholdingTax tax = new WithholdingTax();

    public PayrollCalculator(PayRules rules) {
        this.rules = rules;
    }

    public PayRules getRules() {
        return rules;
    }

    public WithholdingTax getTaxTable() {
        return tax;
    }

    /** The three contributions, in the order they appear on the payslip. */
    public List<Contribution> getContributions() {
        return Collections.unmodifiableList(Arrays.<Contribution>asList(sss, philHealth, pagIbig));
    }

    /**
     * Computes the payslip for one employee and one month.
     *
     * @throws IllegalArgumentException if the entry does not make sense for the
     *         employee's pay type, or if the deductions are more than the pay
     */
    public Payslip compute(Employee employee, WorkRecord work, PayPeriod period) {
        // Polymorphism: the employee object decides what the entry should look like...
        String problem = employee.checkWork(work, rules);
        if (problem != null) {
            throw new IllegalArgumentException(problem);
        }

        // ...and how the earnings are worked out.
        Earnings earnings = employee.computeEarnings(work, rules);
        double gross = earnings.getGrossPay();

        // Polymorphism again: each contribution applies its own rule to the same earnings.
        double[] shares = new double[3];
        List<Contribution> contributions = getContributions();
        for (int i = 0; i < contributions.size(); i++) {
            shares[i] = contributions.get(i).employeeShare(earnings, rules);
        }
        double sssShare = shares[0];
        double philHealthShare = shares[1];
        double pagIbigShare = shares[2];

        // Contributions are not taxed, so they come off before the tax is computed.
        double taxable = Math.max(0, gross - sssShare - philHealthShare - pagIbigShare);
        double withholding = tax.compute(taxable);

        StatutoryDeductions deductions = new StatutoryDeductions(sssShare, philHealthShare,
            pagIbigShare, taxable, withholding);
        Payslip slip = Payslip.forEmployee(employee, period, work, earnings, deductions);

        if (slip.getNetPay() < 0) {
            String total = Money.peso(slip.getTotalDeductions());
            throw new IllegalArgumentException("The deductions (" + total + ") are more than"
                + " the pay. Please check the days, hours or other deductions.");
        }
        return slip;
    }
}
