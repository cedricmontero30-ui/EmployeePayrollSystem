package payroll.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.JComponent;

import payroll.data.PayslipDao.MonthTotal;

/**
 * A bar chart of the net pay released each month, drawn with Java 2D.
 * The latest month is drawn darker.
 */
public class MonthlyChart extends JComponent {

    private static final long serialVersionUID = 1L;

    private final List<MonthTotal> months = new ArrayList<>();

    public MonthlyChart() {
        setPreferredSize(new Dimension(420, 240));
    }

    /** Shows these months, oldest first. Months before the first payroll are left out. */
    public void setMonths(List<MonthTotal> data) {
        months.clear();
        boolean started = false;
        for (MonthTotal m : data) {
            started = started || m.getCount() > 0;
            if (started) {
                months.add(m);
            }
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        if (months.isEmpty()) {
            g2.setColor(Theme.MUTED);
            g2.setFont(Theme.font(Font.ITALIC, 13));
            g2.drawString("No payroll has been run yet.", 10, h / 2);
            g2.dispose();
            return;
        }

        int top = 24;
        int bottom = h - 28;
        int left = 8;
        double max = 1;
        for (MonthTotal m : months) {
            max = Math.max(max, m.getNet());
        }
        // Round the top of the scale up to a tidy number, such as 250,000.
        double step = Math.pow(10, Math.floor(Math.log10(max)));
        double scaleTop = Math.ceil(max / (step / 2)) * (step / 2);

        // Light guide lines at a quarter, half and three quarters.
        g2.setColor(Theme.BORDER);
        for (int i = 0; i <= 4; i++) {
            int y = bottom - (int) ((bottom - top) * i / 4.0);
            g2.drawLine(left, y, w - left, y);
        }

        int slot = (w - 2 * left) / Math.max(months.size(), 1);
        int barWidth = Math.min(64, (int) (slot * 0.56));
        FontMetrics fm;
        for (int i = 0; i < months.size(); i++) {
            MonthTotal m = months.get(i);
            int barHeight = (int) ((bottom - top) * (m.getNet() / scaleTop));
            int x = left + i * slot + (slot - barWidth) / 2;
            int y = bottom - barHeight;
            boolean latest = i == months.size() - 1;
            g2.setColor(latest ? Theme.PRIMARY_DARK : new Color(0x7CC497));
            // Only the top corners are rounded: the bar is drawn taller and cut off at the base line.
            Shape oldClip = g2.getClip();
            g2.clipRect(0, 0, w, bottom);
            g2.fill(new RoundRectangle2D.Double(x, y, barWidth, barHeight + 8, 8, 8));
            g2.setClip(oldClip);

            // Amount above the bar, in thousands: "P190.6K".
            g2.setFont(Theme.font(Font.BOLD, 12));
            g2.setColor(Theme.TEXT);
            fm = g2.getFontMetrics();
            String amount = "\u20B1" + String.format(Locale.US, "%.1fK", m.getNet() / 1000);
            g2.drawString(amount, x + (barWidth - fm.stringWidth(amount)) / 2, y - 6);

            // Month and number of payslips below the bar.
            g2.setFont(Theme.font(Font.PLAIN, 12));
            g2.setColor(Theme.MUTED);
            fm = g2.getFontMetrics();
            String label = Month.of(m.getPeriod().getMonth()).getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                + " (" + m.getCount() + ")";
            g2.drawString(label, x + (barWidth - fm.stringWidth(label)) / 2, bottom + 18);
        }
        g2.dispose();
    }
}
