package payroll.gui;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import payroll.model.Employee;

/**
 * The columns of the Employees table.
 */
public class EmployeeTableModel extends ListTableModel<Employee> {

    private static final long serialVersionUID = 1L;

    /** Ids of the employees who have registered a sign-in account. */
    private Set<Integer> registered = Collections.emptySet();

    public EmployeeTableModel() {
        super("Employee No", "Name", "Pay type", "Rate", "Position", "Department", "Date hired", "Account",
            "Status");
    }

    /** Tells the table which employees have an account; call before setRows(). */
    public void setRegistered(Set<Integer> ids) {
        registered = new HashSet<>(ids);
    }

    /** True if the employee has registered a sign-in account. */
    public boolean isRegistered(Employee e) {
        return registered.contains(e.getId());
    }

    @Override
    protected Object cell(Employee e, int column) {
        switch (column) {
            case 0:
                return e.getEmployeeNo();
            case 1:
                return e.getLastName() + ", " + e.getFirstName();
            case 2:
                return e.getType().getShortLabel();
            case 3:
                return e.getRate();
            case 4:
                return e.getPosition();
            case 5:
                return e.getDepartment();
            case 6:
                return e.getDateHired().toString();
            case 7:
                return isRegistered(e) ? "Registered" : "Not yet";
            default:
                return e.isActive() ? "Active" : "Inactive";
        }
    }
}
