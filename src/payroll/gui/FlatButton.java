package payroll.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;

/**
 * A flat, rounded button in one of three styles.
 *
 * Inheritance and polymorphism: FlatButton extends JButton and overrides
 * paintComponent(), so Swing still handles clicks, focus and keyboard use
 * while the button draws itself in the program's colours.
 */
public class FlatButton extends JButton {

    private static final long serialVersionUID = 1L;

    /** How the button looks. */
    public enum Style {
        /** Green, for the main action of a window, such as Save. */
        PRIMARY,
        /** White with a border, for other actions. */
        SECONDARY,
        /** Red, for deleting. */
        DANGER
    }

    private final Style style;

    public FlatButton(String text, Style style) {
        super(text);
        this.style = style;
        setFont(Theme.font(Font.BOLD, 13));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setForeground(style == Style.SECONDARY ? Theme.TEXT : Color.WHITE);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 88), Math.max(d.height, 36));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        ButtonModel m = getModel();
        Color fill;
        Color line = null;
        if (style == Style.PRIMARY) {
            fill = m.isPressed() ? Theme.PRIMARY_DARK.darker() : m.isRollover() ? Theme.PRIMARY_DARK : Theme.PRIMARY;
        } else if (style == Style.DANGER) {
            fill = m.isPressed() ? Theme.DANGER.darker().darker() : m.isRollover() ? Theme.DANGER.darker() : Theme.DANGER;
        } else {
            fill = m.isPressed() ? Theme.SELECTION : m.isRollover() ? Theme.PRIMARY_LIGHT : Color.WHITE;
            line = Theme.BORDER;
        }
        if (!isEnabled()) {
            fill = new Color(0xE4E9E6);
            line = null;
        }
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        if (line != null) {
            g2.setColor(line);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        }
        if (isFocusOwner() && isEnabled()) {
            // A focus ring, so the button can be found with the Tab key.
            g2.setStroke(new java.awt.BasicStroke(2f));
            g2.setColor(style == Style.SECONDARY ? Theme.PRIMARY : new Color(255, 255, 255, 150));
            g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 8, 8);
        }
        g2.dispose();
        setForeground(!isEnabled() ? new Color(0x8A9690) : style == Style.SECONDARY ? Theme.TEXT : Color.WHITE);
        super.paintComponent(g);
    }
}
