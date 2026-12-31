package payroll.data;

import java.io.File;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * The connection to the SQLite database file, database/payroll.db.
 *
 * SQLite keeps the whole database in that one file, so there is no server to
 * install. When the program opens the file it creates any missing tables,
 * which means the database never has to be imported by hand.
 * The driver is lib/sqlite-jdbc-3.47.1.0.jar.
 */
public final class Database implements AutoCloseable {

    /** The four tables. The same statements are in database/schema.sql. */
    public static final String[] SCHEMA = {
        "CREATE TABLE IF NOT EXISTS employees ("
            + " employee_id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " employee_no TEXT NOT NULL UNIQUE,"
            + " first_name TEXT NOT NULL,"
            + " last_name TEXT NOT NULL,"
            + " pay_type TEXT NOT NULL CHECK (pay_type IN ('MONTHLY', 'DAILY', 'HOURLY')),"
            + " rate REAL NOT NULL CHECK (rate > 0),"
            + " position TEXT NOT NULL DEFAULT '',"
            + " department TEXT NOT NULL DEFAULT '',"
            + " date_hired TEXT NOT NULL,"
            + " active INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0, 1)))",
        "CREATE TABLE IF NOT EXISTS accounts ("
            + " account_id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " username TEXT NOT NULL UNIQUE COLLATE NOCASE,"
            + " password_hash TEXT NOT NULL,"
            + " role TEXT NOT NULL CHECK (role IN ('ADMIN', 'EMPLOYEE')),"
            + " employee_id INTEGER REFERENCES employees (employee_id) ON DELETE CASCADE,"
            + " first_name TEXT NOT NULL DEFAULT '',"
            + " last_name TEXT NOT NULL DEFAULT '')",
        "CREATE TABLE IF NOT EXISTS payslips ("
            + " payslip_id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " employee_id INTEGER NOT NULL REFERENCES employees (employee_id) ON DELETE RESTRICT,"
            + " employee_no TEXT NOT NULL,"
            + " employee_name TEXT NOT NULL,"
            + " pay_type TEXT NOT NULL,"
            + " position TEXT NOT NULL DEFAULT '',"
            + " department TEXT NOT NULL DEFAULT '',"
            + " rate REAL NOT NULL,"
            + " period_year INTEGER NOT NULL,"
            + " period_month INTEGER NOT NULL CHECK (period_month BETWEEN 1 AND 12),"
            + " units REAL NOT NULL DEFAULT 0,"
            + " overtime_hours REAL NOT NULL DEFAULT 0,"
            + " basic_pay REAL NOT NULL,"
            + " overtime_pay REAL NOT NULL,"
            + " absence_deduction REAL NOT NULL,"
            + " gross_pay REAL NOT NULL,"
            + " sss REAL NOT NULL,"
            + " philhealth REAL NOT NULL,"
            + " pagibig REAL NOT NULL,"
            + " taxable_income REAL NOT NULL,"
            + " withholding_tax REAL NOT NULL,"
            + " allowance REAL NOT NULL DEFAULT 0,"
            + " other_deductions REAL NOT NULL DEFAULT 0,"
            + " net_pay REAL NOT NULL,"
            + " created_at TEXT NOT NULL,"
            + " UNIQUE (employee_id, period_year, period_month))",
        "CREATE TABLE IF NOT EXISTS settings ("
            + " setting_key TEXT PRIMARY KEY,"
            + " setting_value TEXT NOT NULL)",
    };

    private final Path file;
    private final Connection connection;

    /** Something to run inside a transaction. */
    public interface Work<T> {
        T run() throws SQLException;
    }

    /** Opens (or creates) the database file and makes sure every table exists. */
    public Database(Path file) throws SQLException {
        this.file = file.toAbsolutePath();
        try {
            Files.createDirectories(this.file.getParent());
        } catch (java.io.IOException e) {
            throw new SQLException("Cannot create the folder " + this.file.getParent(), e);
        }
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("The SQLite driver is missing. Add lib/sqlite-jdbc-3.47.1.0.jar to the build path.");
        }
        connection = DriverManager.getConnection("jdbc:sqlite:" + this.file);
        try (Statement st = connection.createStatement()) {
            // SQLite only checks foreign keys when this is switched on for the connection.
            st.execute("PRAGMA foreign_keys = ON");
            for (String table : SCHEMA) {
                st.execute(table);
            }
        }
    }

    /**
     * Where the database file is kept: database/payroll.db inside the project
     * folder. This works when the program is run from Eclipse (the working
     * folder is the project) and from dist/EmployeePayrollSystem.jar.
     * Run with -Dpayroll.db=path to use a different file.
     */
    public static Path defaultFile() {
        String override = System.getProperty("payroll.db");
        if (override != null && !override.trim().isEmpty()) {
            return Paths.get(override.trim());
        }
        Path here = Paths.get("").toAbsolutePath();
        if (Files.isDirectory(here.resolve("database")) || Files.isDirectory(here.resolve("src"))) {
            return here.resolve("database").resolve("payroll.db");
        }
        // Started by double-clicking the jar in dist: use the folder above dist.
        try {
            File jar = new File(Database.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File project = jar.getParentFile() == null ? null : jar.getParentFile().getParentFile();
            if (project != null && new File(project, "database").isDirectory()) {
                return project.toPath().resolve("database").resolve("payroll.db");
            }
        } catch (URISyntaxException | SecurityException | NullPointerException e) {
            // Fall through to the working folder.
        }
        return here.resolve("database").resolve("payroll.db");
    }

    public Path getFile() {
        return file;
    }

    Connection connection() {
        return connection;
    }

    /**
     * Runs several statements as one unit: either all of them are saved or,
     * if one fails, none of them are.
     */
    public <T> T transaction(Work<T> work) throws SQLException {
        boolean oldAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            T result = work.run();
            connection.commit();
            return result;
        } catch (SQLException | RuntimeException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
