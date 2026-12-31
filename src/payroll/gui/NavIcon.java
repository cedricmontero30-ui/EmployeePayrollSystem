package payroll.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.Icon;

/**
 * Small line icons for the side menu, drawn with Java 2D, so the program
 * needs no image files.
 *
 * Polymorphism: NavIcon implements Swing's Icon interface, so a JButton or
 * JLabel can show it like any other icon.
 */
public class NavIcon implements Icon {

    /** Which picture to draw. */
    public enum Kind {
        DASHBOARD, EMPLOYEES, RUN_PAYROLL, RECORDS, SETTINGS, SIGN_OUT
    }

    private static final int SIZE = 18;

    private final Kind kind;
    private final Color color;

    public NavIcon(Kind kind, Color color) {
        this.kind = kind;
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return SIZE;
    }

    @Override
    public int getIconHeight() {
        return SIZE;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (kind) {
            case DASHBOARD:
                // Four tiles.
                g2.draw(new RoundRectangle2D.Double(2, 2, 6, 6, 2, 2));
                g2.draw(new RoundRectangle2D.Double(10, 2, 6, 6, 2, 2));
                g2.draw(new RoundRectangle2D.Double(2, 10, 6, 6, 2, 2));
                g2.draw(new RoundRectangle2D.Double(10, 10, 6, 6, 2, 2));
                break;
            case EMPLOYEES:
                // A head and shoulders, with a second person behind.
                g2.draw(new Ellipse2D.Double(4, 2, 6, 6));
                g2.draw(new Arc2D.Double(1, 10, 12, 10, 0, 180, Arc2D.OPEN));
                g2.draw(new Arc2D.Double(10, 3, 6, 6, 300, 240, Arc2D.OPEN));
                g2.draw(new Line2D.Double(14, 11, 17, 15));
                break;
            case RUN_PAYROLL:
                // A calculator.
                g2.draw(new RoundRectangle2D.Double(3, 1.5, 12, 15, 3, 3));
                g2.draw(new RoundRectangle2D.Double(5.5, 4, 7, 3, 1, 1));
                for (int row = 0; row < 2; row++) {
                    for (int col = 0; col < 3; col++) {
                        g2.fill(new Ellipse2D.Double(5.2 + col * 3, 9.5 + row * 3, 1.8, 1.8));
                    }
                }
                break;
            case RECORDS:
                // A list with bullet points.
                for (int i = 0; i < 3; i++) {
                    g2.fill(new Ellipse2D.Double(2, 3.2 + i * 5, 2.4, 2.4));
                    g2.draw(new Line2D.Double(7, 4.4 + i * 5, 16, 4.4 + i * 5));
                }
                break;
            case SETTINGS:
                // A gear: a ring with eight teeth.
                g2.draw(new Ellipse2D.Double(6, 6, 6, 6));
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    g2.draw(new Line2D.Double(9 + Math.cos(a) * 5, 9 + Math.sin(a) * 5,
                        9 + Math.cos(a) * 7.5, 9 + Math.sin(a) * 7.5));
                }
                break;
            case SIGN_OUT:
            default:
                // A door with an arrow leaving it.
                Path2D door = new Path2D.Double();
                door.moveTo(9, 2);
                door.lineTo(3, 2);
                door.lineTo(3, 16);
                door.lineTo(9, 16);
                g2.draw(door);
                g2.draw(new Line2D.Double(7, 9, 16, 9));
                g2.draw(new Line2D.Double(13, 6, 16, 9));
                g2.draw(new Line2D.Double(13, 12, 16, 9));
                break;
        }
        g2.dispose();
    }
}
