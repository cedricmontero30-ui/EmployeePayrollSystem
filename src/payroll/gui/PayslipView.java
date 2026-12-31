package payroll.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.JComponent;

import payroll.calc.Money;
import payroll.model.EmployeeType;
import payroll.model.Payslip;

/**
 * Draws a payslip like the paper slip handed to employees: the employee's
 * details, earnings on the left, deductions on the right and the net pay at
 * the bottom.
 *
 * It implements Printable, so the same drawing code is used for the screen
 * and for the printer.
 */
public class PayslipView extends JComponent implements Printable {

    private static final long serialVersionUID = 1L;

    /** The size the slip is drawn at; it is scaled down if the space is smaller. */
    private static final int SLIP_WIDTH = 540;
    private static final int SLIP_HEIGHT = 470;

    private static final DateTimeFormatter SAVED =
        DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a", Locale.ENGLISH);

    private Payslip payslip;
    private boolean saved;
    private String emptyMessage = "No payslip to show yet.";

    public PayslipView() {
        setOpaque(false);
    }

    /**
     * Shows a payslip.
     *
     * @param saved true for a payslip from the records, false for a preview
     */
    public void setPayslip(Payslip payslip, boolean saved) {
        this.payslip = payslip;
        this.saved = saved;
        repaint();
    }

    public Payslip getPayslip() {
        return payslip;
    }

    /** The grey text shown when there is no payslip. */
    public void setEmptyMessage(String message) {
        this.emptyMessage = message;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(SLIP_WIDTH, SLIP_HEIGHT);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        smooth(g2);
        if (payslip == null) {
            g2.setColor(Theme.MUTED);
            g2.setFont(Theme.font(Font.ITALIC, 13));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(emptyMessage, (getWidth() - fm.stringWidth(emptyMessage)) / 2, getHeight() / 2);
            g2.dispose();
            return;
        }
        // Scale the slip down to fit the space (never up), and centre it.
        double scale = Math.min(1.0, Math.min(getWidth() / (double) SLIP_WIDTH, getHeight() / (double) SLIP_HEIGHT));
        int w = (int) (SLIP_WIDTH * scale);
        g2.translate((getWidth() - w) / 2, 0);
        g2.scale(scale, scale);
        paintSlip(g2);
        g2.dispose();
    }

    /** Prints the payslip on one page, scaled to the page width if needed. */
    @Override
    public int print(Graphics g, PageFormat page, int pageIndex) {
        if (pageIndex > 0 || payslip == null) {
            return NO_SUCH_PAGE;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        smooth(g2);
        g2.translate(page.getImageableX(), page.getImageableY());
        double scale = Math.min(1.0, page.getImageableWidth() / SLIP_WIDTH);
        g2.scale(scale, scale);
        paintSlip(g2);
        g2.dispose();
        return PAGE_EXISTS;
    }

    private static void smooth(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    /** Draws the whole slip at SLIP_WIDTH x SLIP_HEIGHT, starting at (0, 0). */
    private void paintSlip(Graphics2D g) {
        Payslip p = payslip;
        int w = SLIP_WIDTH;
        int pad = 22;

        // Paper with a border.
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Double(0, 0, w - 1, SLIP_HEIGHT - 1, 14, 14));
        g.setColor(Theme.BORDER);
        g.draw(new RoundRectangle2D.Double(0, 0, w - 1, SLIP_HEIGHT - 1, 14, 14));

        // Green band at the top.
        g.setColor(Theme.PRIMARY);
        g.fill(new RoundRectangle2D.Double(0, 0, w - 1, 62, 14, 14));
        g.fillRect(0, 40, w - 1, 22);
        g.setColor(Color.WHITE);
        g.setFont(Theme.font(Font.BOLD, 19));
        g.drawString("PAYSLIP", pad, 30);
        g.setFont(Theme.font(Font.PLAIN, 12));
        g.drawString("Employee Payroll Calculator", pad, 49);
        right(g, p.getPeriod().getLabel(), w - pad, 30, Theme.font(Font.BOLD, 16));
        right(g, saved ? "Pay period" : "Preview - not saved yet", w - pad, 49, Theme.font(Font.PLAIN, 12));

        // Employee details.
        int y = 92;
        g.setColor(Theme.TEXT);
        g.setFont(Theme.font(Font.BOLD, 16));
        g.drawString(p.getEmployeeName(), pad, y);
        right(g, p.getEmployeeNo(), w - pad, y, Theme.font(Font.BOLD, 14));
        g.setColor(Theme.MUTED);
        g.setFont(Theme.font(Font.PLAIN, 12));
        y += 20;
        g.drawString(join(p.getPosition(), p.getDepartment()), pad, y);
        y += 17;
        g.drawString(p.getPayType().getLabel() + " \u00B7 " + p.getPayType().getRateLabel() + " "
            + Money.peso(p.getRate()), pad, y);

        // Two columns: earnings and deductions.
        y += 26;
        int mid = w / 2;
        int leftEnd = mid - 14;
        int rightStart = mid + 14;
        heading(g, "EARNINGS", pad, leftEnd, y);
        heading(g, "DEDUCTIONS", rightStart, w - pad, y);
        g.setColor(Theme.BORDER);
        g.drawLine(mid, y - 12, mid, y + 160);

        int rowY = y + 26;
        int step = 22;
        double units = p.getWork().getUnits();
        double ot = p.getWork().getOvertimeHours();
        EmployeeType type = p.getPayType();
        String basicLabel = type == EmployeeType.MONTHLY ? "Basic pay (monthly)"
            : type == EmployeeType.DAILY ? "Basic pay (" + count(units) + " days)" : "Basic pay (" + count(units) + " hrs)";
        line(g, basicLabel, p.getEarnings().getBasicPay(), pad, leftEnd, rowY, false);
        line(g, "Overtime (" + count(ot) + " hrs)", p.getEarnings().getOvertimePay(), pad, leftEnd, rowY + step, false);
        int next = rowY + step * 2;
        if (type == EmployeeType.MONTHLY) {
            line(g, "Less: absences (" + count(units) + " days)", -p.getEarnings().getAbsenceDeduction(),
                pad, leftEnd, next, false);
            next += step;
        }

        line(g, "SSS", p.getDeductions().getSss(), rightStart, w - pad, rowY, false);
        line(g, "PhilHealth", p.getDeductions().getPhilHealth(), rightStart, w - pad, rowY + step, false);
        line(g, "Pag-IBIG", p.getDeductions().getPagIbig(), rightStart, w - pad, rowY + step * 2, false);
        line(g, "Withholding tax", p.getDeductions().getWithholdingTax(), rightStart, w - pad, rowY + step * 3, false);
        line(g, "Other deductions", p.getWork().getOtherDeductions(), rightStart, w - pad, rowY + step * 4, false);

        // Totals line up across both columns.
        int totalY = rowY + step * 5 + 10;
        g.setColor(Theme.BORDER);
        g.drawLine(pad, totalY - 16, leftEnd, totalY - 16);
        g.drawLine(rightStart, totalY - 16, w - pad, totalY - 16);
        line(g, "Gross pay", p.getGrossPay(), pad, leftEnd, totalY, true);
        line(g, "Total deductions", p.getTotalDeductions(), rightStart, w - pad, totalY, true);

        // Summary band with the net pay.
        int bandY = totalY + 22;
        g.setColor(Theme.PRIMARY_LIGHT);
        g.fill(new RoundRectangle2D.Double(pad - 8, bandY, w - 2 * pad + 16, 92, 12, 12));
        g.setFont(Theme.font(Font.PLAIN, 12));
        g.setColor(Theme.MUTED);
        g.drawString("Taxable income", pad + 4, bandY + 24);
        g.drawString("Allowance (non-taxable)", pad + 4, bandY + 44);
        g.setColor(Theme.TEXT);
        right(g, Money.peso(p.getDeductions().getTaxableIncome()), mid - 14, bandY + 24, Theme.font(Font.PLAIN, 12));
        right(g, "+" + Money.peso(p.getWork().getAllowance()), mid - 14, bandY + 44, Theme.font(Font.PLAIN, 12));
        g.setColor(Theme.PRIMARY_DARK);
        g.setFont(Theme.font(Font.BOLD, 13));
        g.drawString("NET PAY", rightStart, bandY + 26);
        g.setColor(Theme.PRIMARY_DARK);
        right(g, Money.peso(p.getNetPay()), w - pad, bandY + 62, Theme.font(Font.BOLD, 26));
        g.setFont(Theme.font(Font.PLAIN, 11));
        g.setColor(Theme.MUTED);
        g.drawString("Gross - deductions + allowance", rightStart, bandY + 80);

        // Footer.
        g.setFont(Theme.font(Font.PLAIN, 11));
        g.setColor(Theme.MUTED);
        String footer = saved ? "Saved " + p.getCreatedAt().format(SAVED)
            : "Check the amounts, then press Save payslip.";
        g.drawString(footer, pad, SLIP_HEIGHT - 16);
        right(g, "SSS, PhilHealth, Pag-IBIG and BIR tax: 2026 rates", w - pad, SLIP_HEIGHT - 16,
            Theme.font(Font.PLAIN, 11));
    }

    /** A small grey column heading with a line under it. */
    private static void heading(Graphics2D g, String text, int x1, int x2, int y) {
        g.setColor(Theme.MUTED);
        g.setFont(Theme.font(Font.BOLD, 11));
        g.drawString(text, x1, y);
        g.setColor(Theme.BORDER);
        g.setStroke(new BasicStroke(1f));
        g.drawLine(x1, y + 7, x2, y + 7);
    }

    /** One line: a label on the left and an amount on the right. */
    private static void line(Graphics2D g, String label, double amount, int x1, int x2, int y, boolean bold) {
        Font font = Theme.font(bold ? Font.BOLD : Font.PLAIN, 13);
        g.setFont(font);
        g.setColor(Theme.TEXT);
        g.drawString(label, x1, y);
        right(g, Money.format(amount), x2, y, font);
    }

    /** Draws text so that it ends at x. */
    private static void right(Graphics2D g, String text, int x, int y, Font font) {
        g.setFont(font);
        g.drawString(text, x - g.getFontMetrics().stringWidth(text), y);
    }

    /** 22.0 becomes "22"; 7.5 stays "7.5". */
    private static String count(double value) {
        if (value == Math.rint(value)) {
            return Long.toString((long) value);
        }
        return String.format(Locale.US, "%.2f", value).replaceAll("0+$", "");
    }

    private static String join(String a, String b) {
        if (a == null || a.isEmpty()) {
            return b == null ? "" : b;
        }
        return b == null || b.isEmpty() ? a : a + " \u00B7 " + b;
    }
}
