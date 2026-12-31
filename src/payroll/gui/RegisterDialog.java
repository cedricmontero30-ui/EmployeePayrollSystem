package payroll.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.time.LocalDate;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

import payroll.model.Employee;
import payroll.service.PayrollException;
import payroll.service.PayrollService;
import payroll.util.ValidationException;
import payroll.util.Validator;

/**
 * Lets an employee who is already on the payroll create their own sign-in
 * account. The employee proves who they are with their employee number,
 * last name and date hired, and chooses a password. The username of the new
 * account is the employee number.
 */
public class RegisterDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final PayrollService service;
    private final Form form = new Form();
    private final JTextField numberField = Fields.text(16);
    private final JTextField lastField = Fields.text(16);
    private final JTextField hiredField = Fields.text(16);
    private final JPasswordField password = Fields.password(16);
    private final JPasswordField repeat = Fields.password(16);
    private final JLabel error = new JLabel(" ");

    /** The employee who registered, or null if the window was cancelled. */
    private Employee registered;

    public RegisterDialog(Window owner, PayrollService service) {
        super(owner, "Create an account", ModalityType.APPLICATION_MODAL);
        this.service = service;
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        form.addRow("Employee No", numberField, "On your payslip or from the payroll officer, e.g. EMP-0007");
        form.addRow("Last name", lastField);
        form.addRow("Date hired", hiredField, "Year-month-day, for example 2025-02-03");
        form.addRow("New password", password, "At least 6 characters, with a letter and a number");
        form.addRow("Repeat password", repeat);
        error.setForeground(Theme.DANGER);
        error.setFont(Theme.font(Font.BOLD, 12));

        FlatButton create = new FlatButton("Create account", FlatButton.Style.PRIMARY);
        FlatButton cancel = new FlatButton("Cancel", FlatButton.Style.SECONDARY);
        create.addActionListener(e -> register());
        cancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(create);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(create);

        JLabel heading = new JLabel("Create your employee account");
        heading.setFont(Theme.font(Font.BOLD, 18));
        heading.setForeground(Theme.TEXT);
        JLabel note = DataTable.note("<html><div style='width:390px'>For employees already added by the payroll "
            + "officer. Your employee number will be your username.</div></html>");
        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(note, BorderLayout.SOUTH);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        bottom.add(error, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.CARD);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));
        root.add(top, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);
        relayout();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** The employee who registered, or null if the window was cancelled. */
    public Employee getRegistered() {
        return registered;
    }

    /** Fits the window to its content, but never narrower than 500 pixels. */
    private void relayout() {
        pack();
        setSize(Math.max(getWidth(), 500), getHeight());
    }

    /** Checks every field, then asks PayrollService to create the account. */
    private void register() {
        form.clearErrors();
        error.setText(" ");
        char[] first = password.getPassword();
        char[] second = repeat.getPassword();
        try {
            String number = form.check(numberField,
                () -> Validator.required(numberField.getText(), "Employee No", 20));
            String last = form.check(lastField, () -> Validator.name(lastField.getText(), "Last name"));
            LocalDate hired = form.check(hiredField,
                () -> Validator.pastDate(hiredField.getText(), "Date hired"));
            form.check(password, () -> Validator.newPassword(first, second));

            registered = service.registerEmployee(number, last, hired, first, second);
            Dialogs.info(this, "Your account is ready, " + registered.getFirstName() + ".\n\n"
                + "Sign in with username " + registered.getEmployeeNo() + " and your new password.");
            dispose();
        } catch (ValidationException | PayrollException e) {
            error.setText("<html><div style='width:420px'>" + e.getMessage() + "</div></html>");
            relayout();
        } finally {
            // Clear the typed passwords from memory.
            Arrays.fill(first, '\0');
            Arrays.fill(second, '\0');
        }
    }
}
