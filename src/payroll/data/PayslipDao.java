package payroll.data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import payroll.model.Earnings;
import payroll.model.EmployeeType;
import payroll.model.PayPeriod;
import payroll.model.Payslip;
import payroll.model.StatutoryDeductions;
import payroll.model.WorkRecord;

/**
 * Saving and reading payslips (the payroll records).
 */
public class PayslipDao extends BaseDao {

    /** Totals for one month, used by the dashboard chart. */
    public static final class MonthTotal {

        private final PayPeriod period;
        private final int count;
        private final double gross;
        private final double net;

        MonthTotal(PayPeriod period, int count, double gross, double net) {
            this.period = period;
            this.count = count;
            this.gross = gross;
            this.net = net;
        }

        public PayPeriod getPeriod() {
            return period;
        }

        public int getCount() {
            return count;
        }

        public double getGross() {
            return gross;
        }

        public double getNet() {
            return net;
        }
    }

    /** Saved times always include the seconds, so they sort correctly as text. */
    private static final DateTimeFormatter SAVED_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public PayslipDao(Database db) {
        super(db);
    }

    // ---- Create ----

    /** Saves a new payslip and puts the new database id into the object. */
    public void insert(Payslip p) throws SQLException {
        WorkRecord w = p.getWork();
        Earnings e = p.getEarnings();
        StatutoryDeductions d = p.getDeductions();
        int id = insert("INSERT INTO payslips (employee_id, employee_no, employee_name, pay_type, position,"
                + " department, rate, period_year, period_month, units, overtime_hours, basic_pay, overtime_pay,"
                + " absence_deduction, gross_pay, sss, philhealth, pagibig, taxable_income, withholding_tax,"
                + " allowance, other_deductions, net_pay, created_at)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            p.getEmployeeId(), p.getEmployeeNo(), p.getEmployeeName(), p.getPayType().name(), p.getPosition(),
            p.getDepartment(), p.getRate(), p.getPeriod().getYear(), p.getPeriod().getMonth(), w.getUnits(),
            w.getOvertimeHours(), e.getBasicPay(), e.getOvertimePay(), e.getAbsenceDeduction(), e.getGrossPay(),
            d.getSss(), d.getPhilHealth(), d.getPagIbig(), d.getTaxableIncome(), d.getWithholdingTax(),
            w.getAllowance(), w.getOtherDeductions(), p.getNetPay(), p.getCreatedAt().format(SAVED_TIME));
        p.setId(id);
    }

    // ---- Read ----

    /** The payslip of an employee for a month, or null if that month has not been run yet. */
    public Payslip findFor(int employeeId, PayPeriod period) throws SQLException {
        List<Payslip> list = query("SELECT * FROM payslips WHERE employee_id = ? AND period_year = ?"
            + " AND period_month = ?", employeeId, period.getYear(), period.getMonth());
        return list.isEmpty() ? null : list.get(0);
    }

    /** Payslips for one month (or every month when period is null) matching the search text. */
    public List<Payslip> find(PayPeriod period, String search) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM payslips WHERE"
            + " (LOWER(employee_no) LIKE ? ESCAPE '\\' OR LOWER(employee_name) LIKE ? ESCAPE '\\'"
            + " OR LOWER(department) LIKE ? ESCAPE '\\')");
        List<Object> values = new ArrayList<>();
        String pattern = like(search);
        values.add(pattern);
        values.add(pattern);
        values.add(pattern);
        if (period != null) {
            sql.append(" AND period_year = ? AND period_month = ?");
            values.add(period.getYear());
            values.add(period.getMonth());
        }
        sql.append(" ORDER BY period_year DESC, period_month DESC, employee_no");
        return query(sql.toString(), values.toArray());
    }

    /** Every payslip of one employee, newest first (for the employee's own page). */
    public List<Payslip> findByEmployee(int employeeId) throws SQLException {
        return query("SELECT * FROM payslips WHERE employee_id = ?"
            + " ORDER BY period_year DESC, period_month DESC", employeeId);
    }

    /** The most recently saved payslips, for the dashboard. */
    public List<Payslip> latest(int limit) throws SQLException {
        return query("SELECT * FROM payslips ORDER BY created_at DESC, payslip_id DESC LIMIT ?", limit);
    }

    public int countForEmployee(int employeeId) throws SQLException {
        return (int) number("SELECT COUNT(*) FROM payslips WHERE employee_id = ?", employeeId);
    }

    /** Every month that has at least one payslip, newest first. */
    public List<PayPeriod> periods() throws SQLException {
        List<PayPeriod> list = new ArrayList<>();
        try (PreparedStatement ps = prepare("SELECT DISTINCT period_year, period_month FROM payslips"
                + " ORDER BY period_year DESC, period_month DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new PayPeriod(rs.getInt(1), rs.getInt(2)));
            }
        }
        return list;
    }

    /** Count, gross and net totals for each of the given months (months with no payslips give zeros). */
    public List<MonthTotal> totals(List<PayPeriod> months) throws SQLException {
        Map<PayPeriod, MonthTotal> byMonth = new LinkedHashMap<>();
        for (PayPeriod p : months) {
            byMonth.put(p, new MonthTotal(p, 0, 0, 0));
        }
        try (PreparedStatement ps = prepare("SELECT period_year, period_month, COUNT(*), SUM(gross_pay), SUM(net_pay)"
                + " FROM payslips GROUP BY period_year, period_month");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PayPeriod p = new PayPeriod(rs.getInt(1), rs.getInt(2));
                if (byMonth.containsKey(p)) {
                    byMonth.put(p, new MonthTotal(p, rs.getInt(3), rs.getDouble(4), rs.getDouble(5)));
                }
            }
        }
        return new ArrayList<>(byMonth.values());
    }

    // ---- Delete ----

    public void delete(int payslipId) throws SQLException {
        execute("DELETE FROM payslips WHERE payslip_id = ?", payslipId);
    }

    // ---- Turning rows into objects ----

    private List<Payslip> query(String sql, Object... values) throws SQLException {
        List<Payslip> list = new ArrayList<>();
        try (PreparedStatement ps = prepare(sql, values); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    private static Payslip map(ResultSet rs) throws SQLException {
        WorkRecord work = new WorkRecord(rs.getDouble("units"), rs.getDouble("overtime_hours"),
            rs.getDouble("allowance"), rs.getDouble("other_deductions"));
        Earnings earnings = new Earnings(rs.getDouble("basic_pay"), rs.getDouble("overtime_pay"),
            rs.getDouble("absence_deduction"));
        StatutoryDeductions deductions = new StatutoryDeductions(rs.getDouble("sss"), rs.getDouble("philhealth"),
            rs.getDouble("pagibig"), rs.getDouble("taxable_income"), rs.getDouble("withholding_tax"));
        Payslip p = new Payslip(rs.getInt("employee_id"), rs.getString("employee_no"), rs.getString("employee_name"),
            EmployeeType.valueOf(rs.getString("pay_type")), rs.getString("position"), rs.getString("department"),
            rs.getDouble("rate"), new PayPeriod(rs.getInt("period_year"), rs.getInt("period_month")),
            work, earnings, deductions);
        p.setId(rs.getInt("payslip_id"));
        p.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
        return p;
    }
}
