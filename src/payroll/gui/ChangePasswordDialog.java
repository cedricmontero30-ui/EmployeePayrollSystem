package payroll.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

import payroll.model.Person;
import payroll.service.PayrollException;
import payroll.service.PayrollService;
import payroll.util.ValidationException;

/**
 * Lets the signed-in person (the administrator or an employee) change their
 * password. The current password must be typed first.
 */
public class ChangePasswordDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final PayrollService service;
    private final Person person;
    private final JPasswordField current = Fields.password(18);
    private final JPasswordField next = Fields.password(18);
    private final JPasswordField repeat = Fields.password(18);
    private final JLabel error = new JLabel(" ");

    public ChangePasswordDialog(Window owner, PayrollService service, Person person) {
        super(owner, "Change password", ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.person = person;
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        Form form = new Form();
        form.addRow("Current password", current);
        form.addRow("New password", next, "At least 6 characters, with a letter and a number");
        form.addRow("Repeat new password", repeat);
        error.setForeground(Theme.DANGER);
        error.setFont(Theme.font(Font.BOLD, 12));

        FlatButton save = new FlatButton("Change password", FlatButton.Style.PRIMARY);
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

        JLabel heading = new JLabel(person.getFullName());
        heading.setFont(Theme.font(Font.BOLD, 16));
        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        bottom.add(error, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Theme.CARD);
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        root.add(heading, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void save() {
        error.setText(" ");
        char[] a = current.getPassword();
        char[] b = next.getPassword();
        char[] c = repeat.getPassword();
        try {
            service.changePassword(person, a, b, c);
            Dialogs.info(this, "Your password was changed.");
            dispose();
        } catch (ValidationException | PayrollException e) {
            error.setText(e.getMessage());
            pack();
        } finally {
            // Clear the typed passwords from memory.
            Arrays.fill(a, '\0');
            Arrays.fill(b, '\0');
            Arrays.fill(c, '\0');
        }
    }
}
