package payroll.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

import payroll.calc.Money;
import payroll.model.Employee;
import payroll.model.EmployeeType;
import payroll.service.PayrollException;
import payroll.service.PayrollService;
import payroll.util.ValidationException;
import payroll.util.Validator;

/**
 * The form for adding a new employee or editing one. Every field is checked
 * before saving; a field with a problem turns red and the reason is shown
 * at the bottom of the form.
 */
public class EmployeeDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final PayrollService service;
    private final Employee original;
    private Employee saved;

    private final Form form = new Form();
    private final JTextField numberField = Fields.text(12);
    private final JTextField firstField = Fields.text(20);
    private final JTextField lastField = Fields.text(20);
    private final JTextField positionField = Fields.text(20);
    private final JComboBox<String> departmentBox = Fields.combo(new JComboBox<>());
    private final JComboBox<EmployeeType> typeBox = Fields.combo(new JComboBox<>(EmployeeType.values()));
    private final JTextField rateField = Fields.amount(12);
    private final JTextField hiredField = Fields.text(12);
    private final JCheckBox activeBox = new JCheckBox("Active (included in payroll runs)");
    private final JLabel rateLabel;
    private final JLabel error = new JLabel(" ");

    /**
     * @param employee the employee to edit, or null to add a new one
     */
    public EmployeeDialog(Window owner, PayrollService service, Employee employee) {
        super(owner, employee == null ? "Add employee" : "Edit employee", ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.original = employee;
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        numberField.setEditable(false);
        numberField.setFocusable(false);
        numberField.setBackground(Theme.BACKGROUND);
        departmentBox.setEditable(true);
        activeBox.setOpaque(false);
        try {
            for (String d : service.departments()) {
                departmentBox.addItem(d);
            }
        } catch (PayrollException e) {
            // The list is only a convenience; a department can still be typed.
        }

        form.addRow("Employee No", numberField, "Given by the system and cannot be changed");
        form.addRow("First name *", firstField);
        form.addRow("Last name *", lastField);
        form.addRow("Position *", positionField);
        form.addRow("Department *", departmentBox, "Pick one or type a new department");
        form.addRow("Pay type *", typeBox);
        rateLabel = form.addRow("Monthly salary *", rateField, " ");
        form.addRow("Date hired *", hiredField, "Year-month-day, for example 2024-07-01");
        form.addRow("Status", activeBox);

        error.setForeground(Theme.DANGER);
        error.setFont(Theme.font(Font.BOLD, 12));

        FlatButton save = new FlatButton(employee == null ? "Add employee" : "Save changes", FlatButton.Style.PRIMARY);
        FlatButton cancel = new FlatButton("Cancel", FlatButton.Style.SECONDARY);
        save.addActionListener(e -> save());
        cancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(save);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(save);
        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        bottom.add(error, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);

        JLabel heading = new JLabel(employee == null ? "New employee" : employee.getFullName());
        heading.setFont(Theme.font(Font.BOLD, 18));
        heading.setForeground(Theme.TEXT);
        JLabel note = DataTable.note("Fields with * are required.");
        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(note, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.CARD);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));
        root.add(top, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        typeBox.addActionListener(e -> updateRateLabel());
        fill(employee);
        updateRateLabel();
        relayout();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** Fits the window to its content, but never narrower than 520 pixels. */
    private void relayout() {
        pack();
        setSize(Math.max(getWidth(), 520), getHeight());
    }

    /** The employee that was saved, or null if the form was cancelled. */
    public Employee getSaved() {
        return saved;
    }

    private void fill(Employee e) {
        if (e == null) {
            try {
                numberField.setText(service.nextEmployeeNo());
            } catch (PayrollException ex) {
                numberField.setText("(new)");
            }
            hiredField.setText(LocalDate.now().toString());
            activeBox.setSelected(true);
            departmentBox.setSelectedItem("");
            return;
        }
        numberField.setText(e.getEmployeeNo());
        firstField.setText(e.getFirstName());
        lastField.setText(e.getLastName());
        positionField.setText(e.getPosition());
        departmentBox.setSelectedItem(e.getDepartment());
        typeBox.setSelectedItem(e.getType());
        rateField.setText(Money.format(e.getRate()).replace(",", ""));
        hiredField.setText(e.getDateHired().toString());
        activeBox.setSelected(e.isActive());
    }

    /** The rate means something different for each pay type, so the label and hint change with it. */
    private void updateRateLabel() {
        EmployeeType type = (EmployeeType) typeBox.getSelectedItem();
        rateLabel.setText(type.getRateLabel() + " *");
        switch (type) {
            case MONTHLY:
                form.setHint(rateField, "Pesos per month. Each day absent is deducted at salary / working days.");
                break;
            case DAILY:
                form.setHint(rateField, "Pesos per day worked.");
                break;
            default:
                form.setHint(rateField, "Pesos per hour worked.");
                break;
        }
    }

    /** Checks every field, then saves. Stops at the first field with a problem. */
    private void save() {
        form.clearErrors();
        error.setText(" ");
        try {
            String first = form.check(firstField,
                () -> Validator.name(firstField.getText(), "First name"));
            String last = form.check(lastField,
                () -> Validator.name(lastField.getText(), "Last name"));
            String position = form.check(positionField,
                () -> Validator.required(positionField.getText(), "Position", 40));
            Object dep = departmentBox.getEditor().getItem();
            String department = form.check(departmentBox,
                () -> Validator.required(dep == null ? "" : dep.toString(), "Department", 30));
            EmployeeType type = (EmployeeType) typeBox.getSelectedItem();
            double rate = form.check(rateField, () -> Validator.amount(rateField.getText(),
                type.getRateLabel(), 0.01, Employee.MAX_RATE));
            LocalDate hired = form.check(hiredField,
                () -> Validator.pastDate(hiredField.getText(), "Date hired"));

            // Polymorphism: the pay type decides which subclass is made
            // (MonthlyEmployee, DailyEmployee or HourlyEmployee).
            String number = original == null ? "" : original.getEmployeeNo();
            Employee e = Employee.create(type, number, first, last, rate);
            e.setPosition(position);
            e.setDepartment(department);
            e.setDateHired(hired);
            e.setActive(activeBox.isSelected());

            if (original == null) {
                service.addEmployee(e);
            } else {
                e.setId(original.getId());
                service.updateEmployee(e);
            }
            saved = e;
            dispose();
        } catch (ValidationException | PayrollException ex) {
            error.setText("<html><div style='width:430px'>" + ex.getMessage().replace("\n", "<br>") + "</div></html>");
            relayout();
        }
    }
}
