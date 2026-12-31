package payroll.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.AbstractBorder;

/**
 * Builds input fields with the program's look, and marks a field in red when
 * what was typed in it is not valid.
 */
public final class Fields {

    /** Client property that tells the border to draw itself red. */
    private static final String ERROR_KEY = "payroll.fieldError";

    private Fields() {
        // Only static methods: no objects of this class.
    }

    /** A rounded border that turns red for an invalid field and green when the field has focus. */
    static final class RoundBorder extends AbstractBorder {

        private static final long serialVersionUID = 1L;

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean error = c instanceof JComponent && Boolean.TRUE.equals(((JComponent) c).getClientProperty(ERROR_KEY));
            Color line = error ? Theme.DANGER : c.hasFocus() ? Theme.PRIMARY : Theme.BORDER;
            g2.setColor(line);
            g2.drawRoundRect(x, y, w - 1, h - 1, 8, 8);
            if (error || c.hasFocus()) {
                g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, 7, 7);
            }
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(7, 10, 7, 10);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(7, 10, 7, 10);
            return insets;
        }
    }

    /** Gives a text field the rounded border and repaints it when focus changes. */
    public static <T extends JTextField> T style(T field) {
        field.setBorder(new RoundBorder());
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.TEXT);
        field.setSelectionColor(Theme.SELECTION);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                field.repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                field.repaint();
            }
        });
        return field;
    }

    public static JTextField text(int columns) {
        return style(new JTextField(columns));
    }

    public static JPasswordField password(int columns) {
        return style(new JPasswordField(columns));
    }

    /** Text fields for amounts line up their digits on the right. */
    public static JTextField amount(int columns) {
        JTextField f = text(columns);
        f.setHorizontalAlignment(JTextField.RIGHT);
        return f;
    }

    /** A drop-down list with the program's colours. */
    public static <T> JComboBox<T> combo(JComboBox<T> box) {
        box.setBackground(Color.WHITE);
        box.setForeground(Theme.TEXT);
        return box;
    }

    /** Marks a field red (true) or back to normal (false). */
    public static void markError(JComponent field, boolean error) {
        field.putClientProperty(ERROR_KEY, error ? Boolean.TRUE : null);
        if (field instanceof JComboBox) {
            field.setBorder(error ? javax.swing.BorderFactory.createLineBorder(Theme.DANGER, 2) : null);
        }
        field.repaint();
    }
}
