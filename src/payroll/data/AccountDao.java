package payroll.data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

/**
 * Sign-in accounts. The administrator has one account. An employee gets an
 * account by registering from the sign-in window (username = employee
 * number), and can then view their own payslips.
 */
public class AccountDao extends BaseDao {

    public static final String ADMIN = "ADMIN";
    public static final String EMPLOYEE = "EMPLOYEE";

    /** One row of the accounts table. */
    public static final class Account {

        private final int id;
        private final String username;
        private final String passwordHash;
        private final String role;
        private final int employeeId;
        private final String firstName;
        private final String lastName;

        Account(int id, String username, String passwordHash, String role, int employeeId,
                String firstName, String lastName) {
            this.id = id;
            this.username = username;
            this.passwordHash = passwordHash;
            this.role = role;
            this.employeeId = employeeId;
            this.firstName = firstName;
            this.lastName = lastName;
        }

        public int getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }

        public String getPasswordHash() {
            return passwordHash;
        }

        public String getRole() {
            return role;
        }

        /** The employee this account belongs to, or 0 for the administrator. */
        public int getEmployeeId() {
            return employeeId;
        }

        public String getFirstName() {
            return firstName;
        }

        public String getLastName() {
            return lastName;
        }
    }

    public AccountDao(Database db) {
        super(db);
    }

    /** The account with this username (any letter case), or null. */
    public Account find(String username) throws SQLException {
        try (PreparedStatement ps = prepare("SELECT * FROM accounts WHERE username = ?", username.trim());
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                return null;
            }
            return new Account(rs.getInt("account_id"), rs.getString("username"), rs.getString("password_hash"),
                rs.getString("role"), rs.getInt("employee_id"), rs.getString("first_name"),
                rs.getString("last_name"));
        }
    }

    public void insertAdmin(String username, String passwordHash, String firstName, String lastName)
            throws SQLException {
        insert("INSERT INTO accounts (username, password_hash, role, first_name, last_name)"
            + " VALUES (?, ?, ?, ?, ?)", username, passwordHash, ADMIN, firstName, lastName);
    }

    public void insertEmployee(String username, String passwordHash, int employeeId) throws SQLException {
        insert("INSERT INTO accounts (username, password_hash, role, employee_id) VALUES (?, ?, ?, ?)",
            username, passwordHash, EMPLOYEE, employeeId);
    }

    /** True if this employee has already registered an account. */
    public boolean existsForEmployee(int employeeId) throws SQLException {
        return number("SELECT COUNT(*) FROM accounts WHERE employee_id = ?", employeeId) > 0;
    }

    /** The ids of every employee who has registered, for the Account column. */
    public Set<Integer> registeredEmployeeIds() throws SQLException {
        Set<Integer> ids = new HashSet<>();
        try (PreparedStatement ps = prepare("SELECT employee_id FROM accounts WHERE employee_id IS NOT NULL");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getInt(1));
            }
        }
        return ids;
    }

    /** Removes an employee's account, so the employee can register again. */
    public int deleteForEmployee(int employeeId) throws SQLException {
        return execute("DELETE FROM accounts WHERE employee_id = ?", employeeId);
    }

    public void updatePassword(int accountId, String passwordHash) throws SQLException {
        execute("UPDATE accounts SET password_hash = ? WHERE account_id = ?", passwordHash, accountId);
    }

    /** How many accounts exist. A brand-new database has none. */
    public int count() throws SQLException {
        return (int) number("SELECT COUNT(*) FROM accounts");
    }
}
