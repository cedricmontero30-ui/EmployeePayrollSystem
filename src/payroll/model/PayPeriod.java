package payroll.model;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Objects;

/**
 * One monthly pay period, for example December 2026.
 */
public final class PayPeriod implements Comparable<PayPeriod> {

    private final int year;
    private final int month;

    public PayPeriod(int year, int month) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be from 1 to 12.");
        }
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("Year must be from 2000 to 2100.");
        }
        this.year = year;
        this.month = month;
    }

    /** The pay period that contains today's date. */
    public static PayPeriod current() {
        LocalDate today = LocalDate.now();
        return new PayPeriod(today.getYear(), today.getMonthValue());
    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    /** For example "December 2026". */
    public String getLabel() {
        return Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + year;
    }

    @Override
    public int compareTo(PayPeriod other) {
        return year != other.year ? Integer.compare(year, other.year) : Integer.compare(month, other.month);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof PayPeriod)) {
            return false;
        }
        PayPeriod p = (PayPeriod) o;
        return year == p.year && month == p.month;
    }

    @Override
    public int hashCode() {
        return Objects.hash(year, month);
    }

    @Override
    public String toString() {
        return getLabel();
    }
}
