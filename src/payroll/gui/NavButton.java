package payroll.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

/**
 * An item of the side menu. The item of the page that is open is drawn
 * highlighted (the buttons are in one ButtonGroup, so only one is selected).
 */
public class NavButton extends JToggleButton {

    private static final long serialVersionUID = 1L;

    public NavButton(String text, NavIcon.Kind icon) {
        super(text, new NavIcon(icon, new Color(0xD7EDE3)));
        setFont(Theme.font(Font.PLAIN, 14));
        setForeground(new Color(0xD7EDE3));
        setHorizontalAlignment(SwingConstants.LEFT);
        setIconTextGap(12);
        setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 12));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // The menu is used with the mouse; keyboard focus stays on the page's own fields.
        setFocusable(false);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (isSelected()) {
            g2.setColor(Theme.SIDEBAR_SELECTED);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            // A small yellow marker on the selected item.
            g2.setColor(Theme.ACCENT);
            g2.fillRoundRect(getWidth() - 10, getHeight() / 2 - 3, 6, 6, 6, 6);
        } else if (getModel().isRollover()) {
            // The mouse is over the item: a lighter background.
            g2.setColor(Theme.SIDEBAR_HOVER);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        }
        g2.dispose();
        setFont(Theme.font(isSelected() ? Font.BOLD : Font.PLAIN, 14));
        setForeground(isSelected() ? Color.WHITE : new Color(0xD7EDE3));
        super.paintComponent(g);
    }
}
