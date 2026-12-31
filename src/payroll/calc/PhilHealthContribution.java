package payroll.calc;

import payroll.model.Earnings;

/**
 * PhilHealth premium.
 *
 * The premium is a percentage of the monthly basic salary (kept between the
 * floor and the ceiling), so overtime pay is not counted. The employer and
 * the employee each pay half.
 */
public class PhilHealthContribution extends Contribution {

    public PhilHealthContribution() {
        super("PhilHealth");
    }

    @Override
    public double employeeShare(Earnings pay, PayRules rules) {
        double base = clamp(pay.getRegularPay(), rules.getPhilHealthFloor(),
            rules.getPhilHealthCeiling());
        double premium = base * rules.getPhilHealthRate();
        // Only the employee's half is deducted from the pay.
        return Money.round(premium / 2);
    }
}
