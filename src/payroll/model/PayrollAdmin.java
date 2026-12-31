package payroll.model;

/**
 * The account that manages employees and runs the payroll.
 *
 * Inheritance: a PayrollAdmin is a Person, so it reuses the name handling
 * of Person and only adds its username.
 */
public class PayrollAdmin extends Person {

    private final String username;

    public PayrollAdmin(String username, String firstName, String lastName) {
        super(firstName, lastName);
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public String getRoleLabel() {
        return "Payroll Administrator";
    }
}
