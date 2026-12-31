package payroll.model;

import payroll.calc.Money;

/**
 * The deductions required by law for one payslip: the employee's shares of
 * SSS, PhilHealth and Pag-IBIG, and the withholding tax.
 */
public final class StatutoryDeductions {

    private final double sss;
    private final double philHealth;
    private final double pagIbig;
    private final double taxableIncome;
    private final double withholdingTax;

    public StatutoryDeductions(double sss, double philHealth, double pagIbig,
                               double taxableIncome, double withholdingTax) {
        this.sss = Money.round(sss);
        this.philHealth = Money.round(philHealth);
        this.pagIbig = Money.round(pagIbig);
        this.taxableIncome = Money.round(taxableIncome);
        this.withholdingTax = Money.round(withholdingTax);
    }

    public double getSss() {
        return sss;
    }

    public double getPhilHealth() {
        return philHealth;
    }

    public double getPagIbig() {
        return pagIbig;
    }

    /** Gross pay minus the three contributions. Tax is computed on this amount. */
    public double getTaxableIncome() {
        return taxableIncome;
    }

    public double getWithholdingTax() {
        return withholdingTax;
    }

    /** SSS + PhilHealth + Pag-IBIG. */
    public double getContributions() {
        return Money.round(sss + philHealth + pagIbig);
    }

    /** Contributions plus withholding tax. */
    public double getTotal() {
        return Money.round(getContributions() + withholdingTax);
    }
}
