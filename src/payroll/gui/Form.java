package payroll.gui;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import payroll.util.ValidationException;

/**
 * A two-column form: a label on the left and a field on the right, with an
 * optional grey hint under the field.
 *
 * It also runs the input checks: check() calls a Validator method, and if
 * the value is not valid it turns that field red, puts the cursor in it and
 * passes the error on, so the window can show the message.
 */
public class Form extends JPanel {

    private static final long serialVersionUID = 1L;

    /** A check that returns a value or throws a ValidationException. */
    public interface Check<T> {
        T run() throws ValidationException;
    }

    private final List<JComponent> fields = new ArrayList<>();
    private int row;

    public Form() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    /** Adds one row and returns the label, so its text can be changed later. */
    public JLabel addRow(String label, JComponent field) {
        return addRow(label, field, null);
    }

    public JLabel addRow(String label, JComponent field, String hint) {
        JLabel name = new JLabel(label);
        name.setFont(Theme.font(Font.BOLD, 13));
        name.setForeground(Theme.TEXT);
        name.setLabelFor(field);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(6, 0, hint == null ? 6 : 0, 14);
        add(name, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, hint == null ? 6 : 0, 0);
        add(field, c);
        row++;

        if (hint != null) {
            JLabel small = new JLabel(hint);
            small.setFont(Theme.font(Font.PLAIN, 11));
            small.setForeground(Theme.MUTED);
            c.gridy = row;
            c.insets = new Insets(2, 2, 6, 0);
            add(small, c);
            field.putClientProperty("payroll.hint", small);
            row++;
        }
        fields.add(field);
        return name;
    }

    /** Changes the grey hint under a field. */
    public void setHint(JComponent field, String text) {
        Object hint = field.getClientProperty("payroll.hint");
        if (hint instanceof JLabel) {
            ((JLabel) hint).setText(text);
        }
    }

    /** Takes every field out of the red error state. */
    public void clearErrors() {
        for (JComponent f : fields) {
            Fields.markError(f, false);
        }
    }

    /** Runs a check for one field; on failure the field is marked red and focused. */
    public <T> T check(JComponent field, Check<T> check) throws ValidationException {
        try {
            return check.run();
        } catch (ValidationException e) {
            Fields.markError(field, true);
            field.requestFocusInWindow();
            throw e;
        }
    }
}
