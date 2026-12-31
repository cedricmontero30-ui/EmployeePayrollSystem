package payroll.service;

/**
 * A problem the user should be told about, such as a wrong password or an
 * employee who cannot be deleted. The message is written for the user.
 */
public class PayrollException extends Exception {

    private static final long serialVersionUID = 1L;

    public PayrollException(String message) {
        super(message);
    }

    public PayrollException(String message, Throwable cause) {
        super(message, cause);
    }
}
