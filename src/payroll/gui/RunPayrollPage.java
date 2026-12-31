package payroll.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import payroll.calc.Money;
import payroll.calc.PayRules;
import payroll.model.Employee;
import payroll.model.EmployeeType;
import payroll.model.MonthlyEmployee;
import payroll.model.PayPeriod;
import payroll.model.Payslip;
import payroll.model.WorkRecord;
import payroll.service.PayrollException;
import payroll.service.PayrollService;
import payroll.util.ValidationException;
import payroll.util.Validator;

/**
 * Where the payroll is computed: choose an employee and a month, type the
 * days or hours, press Compute to see the payslip, then Save it.
 */
public class RunPayrollPage extends Page {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Employee> employeeBox = Fields.combo(new JComboBox<>());
    private final JComboBox<String> monthBox = Fields.combo(new JComboBox<>());
    private final JSpinner yearSpinner = new JSpinner(new SpinnerNumberModel(2026, 2000, 2100, 1));
    private final JTextField unitsField = Fields.amount(10);
    private final JTextField overtimeField = Fields.amount(10);
    private final JTextField allowanceField = Fields.amount(10);
    private final JTextField otherField = Fields.amount(10);
    private final Form form = new Form();
    private final JLabel unitsLabel;
    private final JLabel message = new JLabel(" ");
    private final PayslipView view = new PayslipView();
    private final JLabel existingNote = DataTable.note(" ");
    private final FlatButton saveButton = new FlatButton("Save payslip", FlatButton.Style.PRIMARY);

    /** The computed payslip waiting to be saved, or null. */
    private Payslip preview;

    /** True while the program itself is filling in the fields, so that is not treated as an edit. */
    private boolean filling;

    public RunPayrollPage(PayrollService service, AdminFrame frame) {
        super(service, frame);

        for (Month m : Month.values()) {
            monthBox.addItem(m.getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        }
        // "#" keeps the year from being shown with a comma, like 2,026.
        yearSpinner.setEditor(new JSpinner.NumberEditor(yearSpinner, "#"));
        JPanel period = new JPanel(new BorderLayout(8, 0));
        period.setOpaque(false);
        period.add(monthBox, BorderLayout.CENTER);
        period.add(yearSpinner, BorderLayout.EAST);

        form.addRow("Employee", employeeBox, " ");
        form.addRow("Pay month", period);
        unitsLabel = form.addRow("Days absent", unitsField, " ");
        form.addRow("Overtime hours", overtimeField, "Paid at the overtime rate set in Settings");
        form.addRow("Allowance", allowanceField, "Non-taxable (rice, transport); added to net pay");
        form.addRow("Other deductions", otherField, "Cash advance or loans; taken from net pay");

        message.setFont(Theme.font(Font.BOLD, 12));
        FlatButton compute = new FlatButton("Compute", FlatButton.Style.PRIMARY);
        FlatButton clear = new FlatButton("Clear", FlatButton.Style.SECONDARY);
        compute.addActionListener(e -> compute());
        clear.addActionListener(e -> fillFields());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(compute);
        buttons.add(javax.swing.Box.createHorizontalStrut(8));
        buttons.add(clear);

        JPanel left = new JPanel(new BorderLayout(0, 14));
        left.setOpaque(false);
        left.add(form, BorderLayout.NORTH);
        JPanel leftBottom = new JPanel(new BorderLayout(0, 12));
        leftBottom.setOpaque(false);
        leftBottom.add(message, BorderLayout.NORTH);
        leftBottom.add(buttons, BorderLayout.CENTER);
        left.add(leftBottom, BorderLayout.CENTER);
        Card entryCard = new Card("Payroll entry", left);
        entryCard.setPreferredSize(new Dimension(420, 10));

        view.setEmptyMessage("Fill in the entry and press Compute to see the payslip.");
        saveButton.setEnabled(false);
        saveButton.addActionListener(e -> save());
        JPanel saveBar = new JPanel(new BorderLayout(10, 0));
        saveBar.setOpaque(false);
        saveBar.add(existingNote, BorderLayout.CENTER);
        saveBar.add(saveButton, BorderLayout.EAST);
        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setOpaque(false);
        right.add(view, BorderLayout.CENTER);
        right.add(saveBar, BorderLayout.SOUTH);
        Card previewCard = new Card("Payslip preview", right);

        // The entry keeps its width on the left; the preview gets the rest of the space.
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(entryCard, BorderLayout.WEST);
        body.add(previewCard, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        employeeBox.addActionListener(e -> {
            if (!filling) {
                fillFields();
            }
        });
        monthBox.addActionListener(e -> {
            if (!filling) {
                fillFields();
            }
        });
        yearSpinner.addChangeListener(e -> {
            if (!filling) {
                fillFields();
            }
        });
        // Any change to the numbers means the preview is out of date.
        DocumentListener edited = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                entryChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                entryChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                entryChanged();
            }
        };
        for (JTextField f : new JTextField[] {unitsField, overtimeField, allowanceField, otherField}) {
            f.getDocument().addDocumentListener(edited);
        }
    }

    @Override
    public String getTitle() {
        return "Run Payroll";
    }

    @Override
    public String getSubtitle() {
        return "Compute an employee's pay, contributions and tax for one month";
    }

    @Override
    public void refresh() {
        Employee keep = (Employee) employeeBox.getSelectedItem();
        filling = true;
        try {
            List<Employee> list = service.activeEmployees();
            employeeBox.removeAllItems();
            for (Employee e : list) {
                employeeBox.addItem(e);
            }
            if (keep != null) {
                selectById(keep.getId());
            }
            PayPeriod now = PayPeriod.current();
            if (preview == null) {
                monthBox.setSelectedIndex(now.getMonth() - 1);
                yearSpinner.setValue(now.getYear());
            }
        } catch (PayrollException e) {
            Dialogs.error(this, e.getMessage());
        } finally {
            filling = false;
        }
        fillFields();
    }

    /** Chooses an employee (used when the dashboard sends someone here). */
    public void select(Employee employee) {
        filling = true;
        selectById(employee.getId());
        PayPeriod now = PayPeriod.current();
        monthBox.setSelectedIndex(now.getMonth() - 1);
        yearSpinner.setValue(now.getYear());
        filling = false;
        fillFields();
        unitsField.requestFocusInWindow();
    }

    private void selectById(int id) {
        for (int i = 0; i < employeeBox.getItemCount(); i++) {
            if (employeeBox.getItemAt(i).getId() == id) {
                employeeBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private PayPeriod selectedPeriod() {
        return new PayPeriod((Integer) yearSpinner.getValue(), monthBox.getSelectedIndex() + 1);
    }

    /**
     * Sets the labels for the chosen employee's pay type and fills the fields:
     * with the saved values if this month was already run, otherwise with
     * the usual starting values.
     */
    private void fillFields() {
        Employee e = (Employee) employeeBox.getSelectedItem();
        filling = true;
        form.clearErrors();
        clearPreview("Fill in the entry and press Compute to see the payslip.");
        message.setText(" ");
        existingNote.setText(" ");
        if (e == null) {
            form.setHint(employeeBox, "There are no active employees. Add one on the Employees page.");
            filling = false;
            return;
        }
        PayRules rules = service.getRules();
        unitsLabel.setText(e.getType().getUnitLabel());
        form.setHint(employeeBox, describeRate(e, rules));
        switch (e.getType()) {
            case MONTHLY:
                form.setHint(unitsField, "Each day absent: " + Money.peso(((MonthlyEmployee) e).getDailyRate(rules)));
                break;
            case DAILY:
                form.setHint(unitsField, "Days actually worked this month");
                break;
            default:
                form.setHint(unitsField, "Regular hours worked this month");
                break;
        }

        Payslip existing = null;
        try {
            existing = service.existingPayslip(e, selectedPeriod());
        } catch (PayrollException ex) {
            Dialogs.error(this, ex.getMessage());
        }
        if (existing != null) {
            WorkRecord w = existing.getWork();
            unitsField.setText(number(w.getUnits()));
            overtimeField.setText(number(w.getOvertimeHours()));
            allowanceField.setText(number(w.getAllowance()));
            otherField.setText(number(w.getOtherDeductions()));
            existingNote.setText("<html>" + e.getFirstName() + " already has a payslip for "
                + selectedPeriod().getLabel() + ". Saving again replaces it.</html>");
            existingNote.setForeground(new java.awt.Color(0x9A6700));
        } else {
            unitsField.setText(e.getType() == EmployeeType.MONTHLY ? "0" : "");
            overtimeField.setText("0");
            allowanceField.setText("0");
            otherField.setText("0");
            existingNote.setForeground(Theme.MUTED);
        }
        filling = false;
    }

    /** For example "Monthly salary P28,000.00 - P1,272.73 a day". */
    private static String describeRate(Employee e, PayRules rules) {
        String text = e.getType().getRateLabel() + " " + Money.peso(e.getRate());
        if (e instanceof MonthlyEmployee) {
            text += " \u00B7 " + Money.peso(((MonthlyEmployee) e).getDailyRate(rules)) + " a day";
        }
        return text + " \u00B7 overtime " + Money.peso(e.getHourlyEquivalent(rules) * rules.getOvertimeMultiplier())
            + "/hr";
    }

    private void entryChanged() {
        if (!filling && preview != null) {
            clearPreview("The entry changed. Press Compute to see the new amounts.");
            message.setText(" ");
        }
    }

    private void clearPreview(String text) {
        preview = null;
        view.setPayslip(null, false);
        view.setEmptyMessage(text);
        saveButton.setEnabled(false);
    }

    /** Checks the entry and shows the payslip it gives. Nothing is saved yet. */
    private void compute() {
        form.clearErrors();
        message.setText(" ");
        Employee e = (Employee) employeeBox.getSelectedItem();
        if (e == null) {
            showProblem("Choose an employee first.");
            return;
        }
        PayRules rules = service.getRules();
        try {
            String unitName = e.getType().getUnitLabel();
            double units = form.check(unitsField, () -> {
                double value = Validator.amount(unitsField.getText(), unitName, 0, 744);
                // Polymorphism: each pay type has its own idea of a sensible entry.
                String problem = e.checkWork(new WorkRecord(value, 0, 0, 0), rules);
                if (problem != null) {
                    throw new ValidationException(problem);
                }
                return value;
            });
            double overtime = form.check(overtimeField,
                () -> Validator.amount(overtimeField.getText(), "Overtime hours", 0, 200));
            double allowance = form.check(allowanceField,
                () -> Validator.amount(allowanceField.getText(), "Allowance", 0, 1_000_000));
            double other = form.check(otherField,
                () -> Validator.amount(otherField.getText(), "Other deductions", 0, 1_000_000));

            preview = service.preview(e, new WorkRecord(units, overtime, allowance, other), selectedPeriod());
            view.setPayslip(preview, false);
            saveButton.setEnabled(true);
            message.setForeground(Theme.PRIMARY_DARK);
            message.setText("Computed. Check the payslip, then press Save payslip.");
        } catch (ValidationException | PayrollException ex) {
            showProblem(ex.getMessage());
        }
    }

    /** Saves the computed payslip, asking first if it replaces one. */
    private void save() {
        if (preview == null) {
            return;
        }
        try {
            Employee e = (Employee) employeeBox.getSelectedItem();
            boolean replacing = service.existingPayslip(e, preview.getPeriod()) != null;
            if (replacing && !Dialogs.confirm(this, e.getFullName() + " already has a payslip for "
                    + preview.getPeriod().getLabel() + ".\nReplace it with this one?", "Replace")) {
                return;
            }
            service.savePayslip(preview, replacing);
            view.setPayslip(preview, true);
            saveButton.setEnabled(false);
            message.setForeground(Theme.PRIMARY_DARK);
            message.setText("Saved: " + preview.getEmployeeName() + ", " + preview.getPeriod().getLabel()
                + ", net pay " + Money.peso(preview.getNetPay()) + ".");
            existingNote.setText(" ");
            preview = null;
        } catch (PayrollException ex) {
            showProblem(ex.getMessage());
        }
    }

    private void showProblem(String text) {
        clearPreview("Fix the entry on the left, then press Compute.");
        message.setForeground(Theme.DANGER);
        message.setText("<html><div style='width:350px'>" + text.replace("\n", "<br>") + "</div></html>");
    }

    /** 0.0 becomes "0"; 7.5 stays "7.5". */
    private static String number(double value) {
        return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
    }
}
