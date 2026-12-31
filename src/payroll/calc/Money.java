package payroll.calc;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Helpers for peso amounts: rounding to centavos and formatting for display.
 */
public final class Money {

    private static final DecimalFormat AMOUNT =
        new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));

    private Money() {
        // Only static methods: no objects of this class.
    }

    /**
     * Rounds to two decimal places, with halves going up (1.005 becomes 1.01).
     * BigDecimal is used because plain double rounding can be off by a centavo.
     */
    public static double round(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /** For example 28000 becomes "28,000.00". */
    public static String format(double amount) {
        synchronized (AMOUNT) {
            return AMOUNT.format(round(amount));
        }
    }

    /** For example 28000 becomes "₱28,000.00". */
    public static String peso(double amount) {
        String text = format(Math.abs(amount));
        return (amount < 0 ? "-\u20B1" : "\u20B1") + text;
    }
}
