package payroll.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Short message boxes in the program's own style: information, errors and
 * yes/no questions.
 */
public final class Dialogs {

    /** The kind of message, which sets the colour and symbol of the round badge. */
    private enum Kind {
        INFO(Theme.PRIMARY, "i"),
        ERROR(Theme.DANGER, "!"),
        QUESTION(new Color(0xD68A00), "?");

        private final Color color;
        private final String symbol;

        Kind(Color color, String symbol) {
            this.color = color;
            this.symbol = symbol;
        }
    }

    private Dialogs() {
        // Only static methods: no objects of this class.
    }

    public static void error(Component parent, String message) {
        show(parent, "Employee Payroll Calculator", message, Kind.ERROR, "OK");
    }

    public static void info(Component parent, String message) {
        show(parent, "Employee Payroll Calculator", message, Kind.INFO, "OK");
    }

    /** Asks a yes/no question; true means the user chose the action (for example "Delete"). */
    public static boolean confirm(Component parent, String message, String action) {
        return show(parent, "Please confirm", message, Kind.QUESTION, action, "Cancel") == 0;
    }

    /**
     * Shows the message and waits for a button.
     *
     * @return the index of the button pressed, or -1 if the window was closed
     */
    private static int show(Component parent, String title, String message, Kind kind, String... buttons) {
        Window owner = parent instanceof Window ? (Window) parent
            : parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        int[] choice = {-1};

        JLabel text = new JLabel("<html><div style='width:340px'>"
            + escape(message).replace("\n", "<br>") + "</div></html>");
        text.setFont(Theme.font(Font.PLAIN, 14));
        text.setForeground(Theme.TEXT);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        row.setOpaque(false);
        FlatButton last = null;
        for (int i = 0; i < buttons.length; i++) {
            final int index = i;
            boolean cancel = "Cancel".equals(buttons[i]);
            FlatButton.Style style = cancel ? FlatButton.Style.SECONDARY
                : "Delete".equals(buttons[i]) ? FlatButton.Style.DANGER : FlatButton.Style.PRIMARY;
            FlatButton b = new FlatButton(buttons[i], style);
            b.addActionListener(e -> {
                choice[0] = index;
                dialog.dispose();
            });
            row.add(b);
            last = b;
        }
        // Enter presses the last button: OK, or Cancel in a question, so nothing is deleted by accident.
        dialog.getRootPane().setDefaultButton(last);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW);

        JPanel root = new JPanel(new BorderLayout(16, 18));
        root.setBackground(Theme.CARD);
        root.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(22, 22, 18, 22)));
        JPanel badgeBox = new JPanel(new BorderLayout());
        badgeBox.setOpaque(false);
        badgeBox.add(new Badge(kind), BorderLayout.NORTH);
        root.add(badgeBox, BorderLayout.WEST);
        root.add(text, BorderLayout.CENTER);
        root.add(row, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(owner);
        if (last != null) {
            FlatButton focus = last;
            SwingUtilities.invokeLater(focus::requestFocusInWindow);
        }
        dialog.setVisible(true);
        return choice[0];
    }

    /** Messages are shown as HTML, so characters like < and & are written out safely. */
    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** A round coloured badge with a symbol, drawn with Java 2D. */
    private static final class Badge extends JComponent {

        private static final long serialVersionUID = 1L;

        private final Kind kind;

        Badge(Kind kind) {
            this.kind = kind;
            setPreferredSize(new Dimension(40, 40));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(new Color(kind.color.getRed(), kind.color.getGreen(), kind.color.getBlue(), 36));
            g2.fillOval(0, 0, 40, 40);
            g2.setColor(kind.color);
            g2.fillOval(7, 7, 26, 26);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 16));
            int w = g2.getFontMetrics().stringWidth(kind.symbol);
            g2.drawString(kind.symbol, 20 - w / 2, 26);
            g2.dispose();
        }
    }
}
