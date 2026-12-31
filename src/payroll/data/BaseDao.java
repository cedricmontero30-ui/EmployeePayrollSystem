package payroll.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Shared code for the four DAO (Data Access Object) classes.
 *
 * Inheritance: EmployeeDao, PayslipDao, AccountDao and SettingsDao extend
 * this class, so each of them gets the database connection and these helper
 * methods without repeating them. Every query uses a PreparedStatement with
 * ? placeholders, which keeps typed text from being run as SQL (SQL injection).
 */
public abstract class BaseDao {

    protected final Database db;

    protected BaseDao(Database db) {
        this.db = db;
    }

    protected Connection conn() {
        return db.connection();
    }

    /** Prepares a statement and fills in the ? placeholders in order. */
    protected PreparedStatement prepare(String sql, Object... values) throws SQLException {
        PreparedStatement ps = conn().prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            ps.setObject(i + 1, values[i]);
        }
        return ps;
    }

    /** Runs an INSERT, UPDATE or DELETE and returns how many rows it changed. */
    protected int execute(String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = prepare(sql, values)) {
            return ps.executeUpdate();
        }
    }

    /** Runs an INSERT and returns the new row's id. */
    protected int insert(String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = prepare(sql, values)) {
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn().prepareStatement("SELECT last_insert_rowid()");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** Runs a query that returns a single number, such as a COUNT(*). */
    protected double number(String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = prepare(sql, values); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    /** Turns typed search text into a LIKE pattern, e.g. "san" becomes "%san%". */
    protected static String like(String search) {
        String text = search == null ? "" : search.trim().toLowerCase();
        // Escape the LIKE wildcards so that typing % or _ searches for that character.
        text = text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + text + "%";
    }
}
