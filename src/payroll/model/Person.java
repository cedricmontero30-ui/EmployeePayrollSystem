package payroll.model;

/**
 * Anyone who can use the system: an employee or the payroll administrator.
 *
 * Abstraction: Person is abstract because the system never works with a
 * plain "person", only with a specific kind (an Employee or a PayrollAdmin).
 * Encapsulation: the name fields are private and are only changed through
 * setters that refuse blank values.
 */
public abstract class Person {

    private String firstName;
    private String lastName;

    protected Person(String firstName, String lastName) {
        setFirstName(firstName);
        setLastName(lastName);
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required.");
        }
        this.firstName = firstName.trim();
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required.");
        }
        this.lastName = lastName.trim();
    }

    /** First name followed by last name, for example "Maria Santos". */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /** The role shown in the window header, for example "Payroll Administrator". */
    public abstract String getRoleLabel();
}
