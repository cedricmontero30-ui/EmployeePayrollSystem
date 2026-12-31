package payroll.data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import payroll.model.Employee;
import payroll.model.EmployeeType;

/**
 * Create, read, update and delete (CRUD) for the employees table.
 */
public class EmployeeDao extends BaseDao {

    private static final String COLUMNS = "employee_id, employee_no, first_name, last_name, pay_type,"
        + " rate, position, department, date_hired, active";

    public EmployeeDao(Database db) {
        super(db);
    }

    // ---- Create ----

    /** Saves a new employee and puts the new database id into the object. */
    public void insert(Employee e) throws SQLException {
        int id = insert("INSERT INTO employees (employee_no, first_name, last_name,"
                + " pay_type, rate, position, department, date_hired, active)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            e.getEmployeeNo(), e.getFirstName(), e.getLastName(), e.getType().name(),
            e.getRate(), e.getPosition(), e.getDepartment(), e.getDateHired().toString(),
            e.isActive() ? 1 : 0);
        e.setId(id);
    }

    // ---- Read ----

    /**
     * Employees whose number, name, position or department contains the search
     * text. Pass null for type to include every pay type.
     */
    public List<Employee> find(String search, EmployeeType type, boolean activeOnly) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS + " FROM employees WHERE"
            + " (LOWER(employee_no) LIKE ? ESCAPE '\\' OR LOWER(first_name || ' ' || last_name) LIKE ? ESCAPE '\\'"
            + " OR LOWER(position) LIKE ? ESCAPE '\\' OR LOWER(department) LIKE ? ESCAPE '\\')");
        List<Object> values = new ArrayList<>();
        String pattern = like(search);
        for (int i = 0; i < 4; i++) {
            values.add(pattern);
        }
        if (type != null) {
            sql.append(" AND pay_type = ?");
            values.add(type.name());
        }
        if (activeOnly) {
            sql.append(" AND active = 1");
        }
        sql.append(" ORDER BY employee_no");
        return query(sql.toString(), values.toArray());
    }

    public Employee findById(int id) throws SQLException {
        List<Employee> list = query("SELECT " + COLUMNS + " FROM employees WHERE employee_id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    /** The employee with this employee number (any letter case), or null. */
    public Employee findByNumber(String employeeNo) throws SQLException {
        List<Employee> list = query("SELECT " + COLUMNS + " FROM employees WHERE UPPER(employee_no) = ?",
            employeeNo.trim().toUpperCase());
        return list.isEmpty() ? null : list.get(0);
    }

    /** The next free employee number, for example "EMP-0009". */
    public String nextEmployeeNo() throws SQLException {
        double highest = number("SELECT COALESCE(MAX(CAST(SUBSTR(employee_no, 5) AS INTEGER)), 0) FROM employees");
        return String.format("EMP-%04d", (int) highest + 1);
    }

    public int countActive() throws SQLException {
        return (int) number("SELECT COUNT(*) FROM employees WHERE active = 1");
    }

    /** The departments already used, for the drop-down list in the employee form. */
    public List<String> departments() throws SQLException {
        List<String> list = new ArrayList<>();
        try (PreparedStatement ps = prepare("SELECT DISTINCT department FROM employees"
                + " WHERE department <> '' ORDER BY department");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        }
        return list;
    }

    // ---- Update ----

    public void update(Employee e) throws SQLException {
        execute("UPDATE employees SET first_name = ?, last_name = ?, pay_type = ?,"
                + " rate = ?, position = ?, department = ?, date_hired = ?, active = ?"
                + " WHERE employee_id = ?",
            e.getFirstName(), e.getLastName(), e.getType().name(), e.getRate(),
            e.getPosition(), e.getDepartment(), e.getDateHired().toString(),
            e.isActive() ? 1 : 0, e.getId());
    }

    // ---- Delete ----

    public void delete(int employeeId) throws SQLException {
        execute("DELETE FROM employees WHERE employee_id = ?", employeeId);
    }

    // ---- Turning rows into objects ----

    private List<Employee> query(String sql, Object... values) throws SQLException {
        List<Employee> list = new ArrayList<>();
        try (PreparedStatement ps = prepare(sql, values); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    /** Builds the right Employee subclass from one row, based on pay_type. */
    private static Employee map(ResultSet rs) throws SQLException {
        EmployeeType type = EmployeeType.valueOf(rs.getString("pay_type"));
        Employee e = Employee.create(type, rs.getString("employee_no"), rs.getString("first_name"),
            rs.getString("last_name"), rs.getDouble("rate"));
        e.setId(rs.getInt("employee_id"));
        e.setPosition(rs.getString("position"));
        e.setDepartment(rs.getString("department"));
        e.setDateHired(LocalDate.parse(rs.getString("date_hired")));
        e.setActive(rs.getInt("active") == 1);
        return e;
    }
}
