package payroll.calc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Monthly withholding tax on compensation, using the BIR table under the
 * TRAIN law (RA 10963) that took effect on January 1, 2023 and still applies.
 *
 *   Taxable pay per month         Tax
 *   P20,833 and below             0
 *   over P20,833 to P33,332       15% of the excess over P20,833
 *   P33,333 to P66,666            P1,875.00 + 20% of the excess over P33,333
 *   P66,667 to P166,666           P8,541.80 + 25% of the excess over P66,667
 *   P166,667 to P666,666          P33,541.80 + 30% of the excess over P166,667
 *   P666,667 and above            P183,541.80 + 35% of the excess over P666,667
 *
 * The table is set by law, so it is not editable in Settings.
 */
public class WithholdingTax {

    /** One row of the tax table. */
    public static final class Bracket {

        private final double over;
        private final double baseTax;
        private final double rate;

        Bracket(double over, double baseTax, double rate) {
            this.over = over;
            this.baseTax = baseTax;
            this.rate = rate;
        }

        /** The bracket applies to taxable pay above this amount. */
        public double getOver() {
            return over;
        }

        /** The fixed tax for this bracket. */
        public double getBaseTax() {
            return baseTax;
        }

        /** The percentage taken from the amount above getOver(). */
        public double getRate() {
            return rate;
        }
    }

    private final List<Bracket> brackets = new ArrayList<>();

    public WithholdingTax() {
        // Listed from the highest bracket down, so the first match is the right one.
        brackets.add(new Bracket(666_667, 183_541.80, 0.35));
        brackets.add(new Bracket(166_667, 33_541.80, 0.30));
        brackets.add(new Bracket(66_667, 8_541.80, 0.25));
        brackets.add(new Bracket(33_333, 1_875.00, 0.20));
        brackets.add(new Bracket(20_833, 0, 0.15));
    }

    /** The tax for one month of taxable pay. */
    public double compute(double taxablePay) {
        for (Bracket b : brackets) {
            if (taxablePay > b.over) {
                return Money.round(b.baseTax + (taxablePay - b.over) * b.rate);
            }
        }
        return 0; // P20,833 and below is not taxed.
    }

    /** The table rows from the lowest bracket up, for showing in Settings. */
    public List<Bracket> getBrackets() {
        List<Bracket> lowestFirst = new ArrayList<>(brackets);
        Collections.reverse(lowestFirst);
        return lowestFirst;
    }
}
