package payroll.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

/**
 * Input validation for the forms. Each method either returns the cleaned-up
 * value or throws a ValidationException with a message for the user.
 */
public final class Validator {

    /** Letters (any language), spaces, dots, hyphens and apostrophes, e.g. "Ma. Cristina", "Dela Cruz". */
    private static final Pattern NAME = Pattern.compile("[\\p{L} .'-]+");

    /** Dates are typed as year-month-day, e.g. 2024-07-01. "uuuu" with STRICT rejects 2024-02-30. */
    private static final DateTimeFormatter DATE =
        DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private Validator() {
        // Only static methods: no objects of this class.
    }

    /** A required piece of text, trimmed, no longer than maxLength. */
    public static String required(String text, String label, int maxLength) throws ValidationException {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            throw new ValidationException(label + " is required.");
        }
        if (value.length() > maxLength) {
            throw new ValidationException(label + " must be " + maxLength + " characters or fewer.");
        }
        return value;
    }

    /** Optional text: may be blank, but not longer than maxLength. */
    public static String optional(String text, String label, int maxLength) throws ValidationException {
        String value = text == null ? "" : text.trim();
        if (value.length() > maxLength) {
            throw new ValidationException(label + " must be " + maxLength + " characters or fewer.");
        }
        return value;
    }

    /** A person's name: required, letters only (no digits or symbols). */
    public static String name(String text, String label) throws ValidationException {
        String value = required(text, label, 40);
        if (!NAME.matcher(value).matches()) {
            throw new ValidationException(label + " can only have letters, spaces, dots, hyphens and apostrophes.");
        }
        return value;
    }

    /**
     * A peso amount or other decimal number from min to max.
     * Commas are allowed ("25,000"), and at most two decimal places.
     */
    public static double amount(String text, String label, double min, double max)
            throws ValidationException {
        String value = text == null ? "" : text.trim().replace(",", "");
        if (value.isEmpty()) {
            throw new ValidationException(label + " is required. Enter 0 if there is none.");
        }
        double number;
        try {
            number = Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " must be a number, like 25000 or 650.50.");
        }
        if (Double.isNaN(number) || Double.isInfinite(number)) {
            throw new ValidationException(label + " must be a number, like 25000 or 650.50.");
        }
        int dot = value.indexOf('.');
        if (dot >= 0 && value.length() - dot - 1 > 2) {
            throw new ValidationException(label + " can have at most two decimal places.");
        }
        if (number < min || number > max) {
            throw new ValidationException(label + " must be from " + plain(min)
                + " to " + plain(max) + ".");
        }
        return number;
    }

    /** A whole number from min to max. */
    public static int wholeNumber(String text, String label, int min, int max) throws ValidationException {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            throw new ValidationException(label + " is required.");
        }
        int number;
        try {
            number = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " must be a whole number, like " + min + ".");
        }
        if (number < min || number > max) {
            throw new ValidationException(label + " must be from " + min + " to " + max + ".");
        }
        return number;
    }

    /** A date typed as yyyy-MM-dd that is not in the future. */
    public static LocalDate pastDate(String text, String label) throws ValidationException {
        String value = required(text, label, 10);
        LocalDate date;
        try {
            date = LocalDate.parse(value, DATE);
        } catch (DateTimeParseException e) {
            throw new ValidationException(label + " must be a real date written as yyyy-mm-dd, like 2024-07-01.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new ValidationException(label + " cannot be in the future.");
        }
        if (date.getYear() < 1950) {
            throw new ValidationException(label + " looks too early. Please check the year.");
        }
        return date;
    }

    /** A new password: at least 6 characters, with at least one letter and one digit. */
    public static String newPassword(char[] password, char[] repeat) throws ValidationException {
        String value = new String(password);
        if (value.length() < 6) {
            throw new ValidationException("The new password must be at least 6 characters long.");
        }
        if (!value.matches(".*[A-Za-z].*") || !value.matches(".*\\d.*")) {
            throw new ValidationException("The new password needs at least one letter and one number.");
        }
        if (!value.equals(new String(repeat))) {
            throw new ValidationException("The two new passwords do not match.");
        }
        return value;
    }

    /** 25000.0 becomes "25,000"; 1.25 stays "1.25". */
    private static String plain(double number) {
        if (number == Math.rint(number)) {
            return String.format("%,d", (long) number);
        }
        return String.format("%,.2f", number);
    }
}
