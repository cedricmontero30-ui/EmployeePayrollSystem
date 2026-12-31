package payroll.model;

import payroll.calc.Money;

/**
 * The earnings part of a payslip: basic pay, overtime pay and any deduction
 * for absences. All amounts are rounded to centavos when the object is made.
 */
public final class Earnings {

    private final double basicPay;
    private final double overtimePay;
    private final double absenceDeduction;

    public Earnings(double basicPay, double overtimePay, double absenceDeduction) {
        this.basicPay = Money.round(basicPay);
        this.overtimePay = Money.round(overtimePay);
        this.absenceDeduction = Money.round(absenceDeduction);
    }

    public double getBasicPay() {
        return basicPay;
    }

    public double getOvertimePay() {
        return overtimePay;
    }

    public double getAbsenceDeduction() {
        return absenceDeduction;
    }

    /** Basic pay minus absences, without overtime. PhilHealth and Pag-IBIG use this amount. */
    public double getRegularPay() {
        return Money.round(basicPay - absenceDeduction);
    }

    /** Basic pay plus overtime, minus absences. */
    public double getGrossPay() {
        return Money.round(basicPay + overtimePay - absenceDeduction);
    }
}
