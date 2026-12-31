package payroll.util;

/**
 * Thrown when something typed in a form is not valid. The message is written
 * for the user, for example "Rate must be a number, like 25000 or 650.50."
 */
public class ValidationException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
