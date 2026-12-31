package payroll.gui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * A white panel with rounded corners and an optional title, used to group
 * things on every page.
 */
public class Card extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int ARC = 14;

    /** A card with no title. */
    public Card() {
        super(new BorderLayout(0, 10));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
    }

    /** A card with a bold title at the top and the content below it. */
    public Card(String title, JComponent content) {
        this();
        JLabel heading = new JLabel(title);
        heading.setFont(Theme.font(Font.BOLD, 15));
        heading.setForeground(Theme.TEXT);
        add(heading, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.CARD);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        g2.dispose();
        super.paintComponent(g);
    }
}
