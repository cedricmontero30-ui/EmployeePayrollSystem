package payroll.data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import payroll.calc.PayRules;

/**
 * Saves the pay rules (contribution rates and limits) as key-value rows in
 * the settings table, so changes made in Settings are kept after closing.
 */
public class SettingsDao extends BaseDao {

    public SettingsDao(Database db) {
        super(db);
    }

    /** Reads the saved rules. Anything not saved yet keeps its 2026 default. */
    public PayRules load() throws SQLException {
        Map<String, Double> saved = new HashMap<>();
        try (PreparedStatement ps = prepare("SELECT setting_key, setting_value FROM settings");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                try {
                    saved.put(rs.getString(1), Double.parseDouble(rs.getString(2)));
                } catch (NumberFormatException e) {
                    // A damaged value is skipped and the default is used instead.
                }
            }
        }
        PayRules r = new PayRules();
        try {
            r.setSssEmployeeRate(get(saved, "sss_rate", r.getSssEmployeeRate()));
            r.setSssCreditRange(get(saved, "sss_min_credit", r.getSssMinCredit()),
                get(saved, "sss_max_credit", r.getSssMaxCredit()));
            r.setPhilHealthRate(get(saved, "philhealth_rate", r.getPhilHealthRate()));
            r.setPhilHealthRange(get(saved, "philhealth_floor", r.getPhilHealthFloor()),
                get(saved, "philhealth_ceiling", r.getPhilHealthCeiling()));
            r.setPagIbigRate(get(saved, "pagibig_rate", r.getPagIbigRate()));
            r.setPagIbigMaxSalary(get(saved, "pagibig_max_salary", r.getPagIbigMaxSalary()));
            r.setWorkingDaysPerMonth((int) get(saved, "working_days", r.getWorkingDaysPerMonth()));
            r.setOvertimeMultiplier(get(saved, "overtime_multiplier", r.getOvertimeMultiplier()));
        } catch (IllegalArgumentException e) {
            // Values edited outside the program that are out of range: go back to the defaults.
            return new PayRules();
        }
        return r;
    }

    /** Saves every rule in one transaction. */
    public void save(PayRules r) throws SQLException {
        db.transaction(() -> {
            put("sss_rate", r.getSssEmployeeRate());
            put("sss_min_credit", r.getSssMinCredit());
            put("sss_max_credit", r.getSssMaxCredit());
            put("philhealth_rate", r.getPhilHealthRate());
            put("philhealth_floor", r.getPhilHealthFloor());
            put("philhealth_ceiling", r.getPhilHealthCeiling());
            put("pagibig_rate", r.getPagIbigRate());
            put("pagibig_max_salary", r.getPagIbigMaxSalary());
            put("working_days", r.getWorkingDaysPerMonth());
            put("overtime_multiplier", r.getOvertimeMultiplier());
            return null;
        });
    }

    private void put(String key, double value) throws SQLException {
        execute("INSERT INTO settings (setting_key, setting_value) VALUES (?, ?)"
            + " ON CONFLICT (setting_key) DO UPDATE SET setting_value = excluded.setting_value",
            key, Double.toString(value));
    }

    private static double get(Map<String, Double> saved, String key, double fallback) {
        Double value = saved.get(key);
        return value == null ? fallback : value;
    }
}
