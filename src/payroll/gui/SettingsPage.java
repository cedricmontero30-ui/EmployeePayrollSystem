package payroll.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.Locale;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import payroll.calc.Money;
import payroll.calc.PayRules;
import payroll.calc.WithholdingTax;
import payroll.model.PayrollAdmin;
import payroll.service.PayrollException;
import payroll.service.PayrollService;
import payroll.util.ValidationException;
import payroll.util.Validator;

/**
 * The contribution rates and limits (editable, saved in the database), the
 * BIR tax table (read only) and the administrator's password.
 */
public class SettingsPage extends Page {

    private static final long serialVersionUID = 1L;

    private final Form form = new Form();
    private final JTextField sssRate = Fields.amount(8);
    private final JTextField sssMin = Fields.amount(8);
    private final JTextField sssMax = Fields.amount(8);
    private final JTextField phRate = Fields.amount(8);
    private final JTextField phFloor = Fields.amount(8);
    private final JTextField phCeiling = Fields.amount(8);
    private final JTextField piRate = Fields.amount(8);
    private final JTextField piMax = Fields.amount(8);
    private final JTextField workDays = Fields.amount(8);
    private final JTextField overtime = Fields.amount(8);
    private final JLabel message = new JLabel(" ");

    public SettingsPage(PayrollService service, AdminFrame frame, PayrollAdmin admin) {
        super(service, frame);

        form.addRow("SSS employee share (%)", sssRate);
        form.addRow("SSS lowest credit", sssMin);
        form.addRow("SSS highest credit", sssMax, "Monthly salary credit (2026)");
        form.addRow("PhilHealth premium (%)", phRate, "The employee pays half");
        form.addRow("PhilHealth salary floor", phFloor);
        form.addRow("PhilHealth salary ceiling", phCeiling);
        form.addRow("Pag-IBIG employee share (%)", piRate, "1% if the pay is \u20B11,500 or less");
        form.addRow("Pag-IBIG max. fund salary", piMax);
        form.addRow("Working days per month", workDays);
        form.addRow("Overtime multiplier", overtime, "1.25 = overtime pays 25% more");

        message.setFont(Theme.font(Font.BOLD, 12));
        FlatButton save = new FlatButton("Save settings", FlatButton.Style.PRIMARY);
        FlatButton defaults = new FlatButton("Restore 2026 defaults", FlatButton.Style.SECONDARY);
        save.addActionListener(e -> save());
        defaults.addActionListener(e -> {
            fill(new PayRules());
            message.setForeground(Theme.MUTED);
            message.setText("The 2026 defaults are filled in. Press Save settings to use them.");
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(save);
        buttons.add(javax.swing.Box.createHorizontalStrut(8));
        buttons.add(defaults);
        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(message, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);
        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setOpaque(false);
        left.add(form, BorderLayout.NORTH);
        left.add(bottom, BorderLayout.SOUTH);
        Card ratesCard = new Card("Contribution rates", left);

        // The BIR table, read only.
        ListTableModel<String[]> taxModel = new ListTableModel<String[]>("Taxable pay per month", "Tax") {
            private static final long serialVersionUID = 1L;

            @Override
            protected Object cell(String[] row, int column) {
                return row[column];
            }
        };
        taxModel.setRows(taxRows(service.getCalculator().getTaxTable()));
        DataTable taxTable = new DataTable(taxModel);
        taxTable.setAutoCreateRowSorter(false);
        taxTable.setColumnWidths(190, 310);
        JPanel taxBox = new JPanel(new BorderLayout(0, 8));
        taxBox.setOpaque(false);
        taxBox.add(DataTable.note("BIR table under the TRAIN law, in force since January 1, 2023."), BorderLayout.NORTH);
        taxBox.add(taxTable.inScrollPane(), BorderLayout.CENTER);
        taxBox.add(DataTable.note("Taxable pay = gross pay - SSS - PhilHealth - Pag-IBIG."), BorderLayout.SOUTH);
        Card taxCard = new Card("Withholding tax table", taxBox);

        // The administrator's account.
        FlatButton password = new FlatButton("Change password", FlatButton.Style.SECONDARY);
        password.addActionListener(e ->
            new ChangePasswordDialog(SwingUtilities.getWindowAncestor(this), service, admin).setVisible(true));
        JPanel accountBox = new JPanel(new BorderLayout(0, 10));
        accountBox.setOpaque(false);
        JLabel who = new JLabel("Signed in as " + admin.getUsername() + " (" + admin.getFullName() + ")");
        who.setForeground(Theme.TEXT);
        accountBox.add(who, BorderLayout.NORTH);
        accountBox.add(DataTable.note("<html>Database file: " + service.getDatabase().getFile() + "</html>"),
            BorderLayout.CENTER);
        JPanel passwordRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        passwordRow.setOpaque(false);
        passwordRow.add(password);
        accountBox.add(passwordRow, BorderLayout.SOUTH);
        Card accountCard = new Card("Account", accountBox);

        JPanel right = new JPanel(new BorderLayout(0, 16));
        right.setOpaque(false);
        right.add(taxCard, BorderLayout.CENTER);
        right.add(accountCard, BorderLayout.SOUTH);

        right.setPreferredSize(new java.awt.Dimension(540, 10));
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(ratesCard, BorderLayout.CENTER);
        body.add(right, BorderLayout.EAST);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public String getTitle() {
        return "Settings";
    }

    @Override
    public String getSubtitle() {
        return "Contribution rates, the tax table and your password";
    }

    @Override
    public void refresh() {
        form.clearErrors();
        message.setText(" ");
        fill(service.getRules());
    }

    private void fill(PayRules r) {
        sssRate.setText(percent(r.getSssEmployeeRate()));
        sssMin.setText(plain(r.getSssMinCredit()));
        sssMax.setText(plain(r.getSssMaxCredit()));
        phRate.setText(percent(r.getPhilHealthRate()));
        phFloor.setText(plain(r.getPhilHealthFloor()));
        phCeiling.setText(plain(r.getPhilHealthCeiling()));
        piRate.setText(percent(r.getPagIbigRate()));
        piMax.setText(plain(r.getPagIbigMaxSalary()));
        workDays.setText(Integer.toString(r.getWorkingDaysPerMonth()));
        overtime.setText(plain(r.getOvertimeMultiplier()));
    }

    /** Checks every field, then saves the rules to the database. */
    private void save() {
        form.clearErrors();
        message.setText(" ");
        try {
            PayRules r = new PayRules();
            r.setSssEmployeeRate(form.check(sssRate,
                () -> Validator.amount(sssRate.getText(), "SSS employee share", 0, 20)) / 100);
            double min = form.check(sssMin, () -> Validator.amount(sssMin.getText(), "SSS lowest credit", 1, 1_000_000));
            double max = form.check(sssMax, () -> Validator.amount(sssMax.getText(), "SSS highest credit", 1, 1_000_000));
            r.setPhilHealthRate(form.check(phRate,
                () -> Validator.amount(phRate.getText(), "PhilHealth premium", 0, 20)) / 100);
            double floor = form.check(phFloor,
                () -> Validator.amount(phFloor.getText(), "PhilHealth floor", 1, 10_000_000));
            double ceiling = form.check(phCeiling,
                () -> Validator.amount(phCeiling.getText(), "PhilHealth ceiling", 1, 10_000_000));
            r.setPagIbigRate(form.check(piRate,
                () -> Validator.amount(piRate.getText(), "Pag-IBIG employee share", 0, 20)) / 100);
            r.setPagIbigMaxSalary(form.check(piMax,
                () -> Validator.amount(piMax.getText(), "Pag-IBIG maximum fund salary", 1, 1_000_000)));
            r.setWorkingDaysPerMonth(form.check(workDays,
                () -> Validator.wholeNumber(workDays.getText(), "Working days per month", 1, 31)));
            r.setOvertimeMultiplier(form.check(overtime,
                () -> Validator.amount(overtime.getText(), "Overtime multiplier", 1, 3)));

            // The lower limit must be below the upper one; PayRules checks this.
            try {
                r.setSssCreditRange(min, max);
            } catch (IllegalArgumentException e) {
                Fields.markError(sssMax, true);
                throw new ValidationException(e.getMessage());
            }
            try {
                r.setPhilHealthRange(floor, ceiling);
            } catch (IllegalArgumentException e) {
                Fields.markError(phCeiling, true);
                throw new ValidationException(e.getMessage());
            }

            service.saveRules(r);
            message.setForeground(Theme.PRIMARY_DARK);
            message.setText("Saved. New payroll runs will use these rates; saved payslips do not change.");
        } catch (ValidationException | PayrollException e) {
            message.setForeground(Theme.DANGER);
            message.setText("<html><div style='width:380px'>" + e.getMessage() + "</div></html>");
        }
    }

    /** The tax table as text rows, for example {"P20,833 to P33,332", "15% of the excess over P20,833"}. */
    private static List<String[]> taxRows(WithholdingTax tax) {
        List<WithholdingTax.Bracket> brackets = tax.getBrackets();
        List<String[]> rows = new java.util.ArrayList<>();
        rows.add(new String[] {pesos(brackets.get(0).getOver()) + " and below", "No tax"});
        for (int i = 0; i < brackets.size(); i++) {
            WithholdingTax.Bracket b = brackets.get(i);
            // The first bracket starts just above P20,833; the others start at their own amount.
            String from = i == 0 ? "Over " + pesos(b.getOver()) : pesos(b.getOver());
            String range = i + 1 < brackets.size()
                ? from + " - " + pesos(brackets.get(i + 1).getOver() - 1)
                : pesos(b.getOver()) + " and above";
            String rate = Math.round(b.getRate() * 100) + "% of excess over " + pesos(b.getOver());
            rows.add(new String[] {range, b.getBaseTax() == 0 ? rate : Money.peso(b.getBaseTax()) + " + " + rate});
        }
        return rows;
    }

    private static String pesos(double amount) {
        return "\u20B1" + String.format(Locale.US, "%,d", (long) amount);
    }

    private static String percent(double rate) {
        return plain(rate * 100);
    }

    /** 5000.0 becomes "5000"; 1.25 stays "1.25". */
    private static String plain(double value) {
        double rounded = Math.round(value * 100) / 100.0;
        return rounded == Math.rint(rounded) ? Long.toString((long) rounded) : Double.toString(rounded);
    }
}
