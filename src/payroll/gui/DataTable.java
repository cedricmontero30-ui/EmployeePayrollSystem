package payroll.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableModel;

import payroll.calc.Money;

/**
 * A JTable with the program's look: taller rows, striped rows, a plain
 * header and peso amounts lined up on the right.
 */
public class DataTable extends JTable {

    private static final long serialVersionUID = 1L;

    /** Draws ordinary cells: striped background, a little padding. */
    private static class CellRenderer extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            if (!selected) {
                setBackground(row % 2 == 0 ? Color.WHITE : Theme.ROW_STRIPE);
                setForeground("Inactive".equals(value) ? Theme.DANGER
                    : "Not yet".equals(value) ? Theme.MUTED : Theme.TEXT);
            }
            return this;
        }
    }

    /**
     * Draws Double cells as pesos on the right, for example "28,000.00".
     * Inheritance: it reuses CellRenderer and only changes the text and alignment.
     */
    private static final class MoneyRenderer extends CellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setText(value instanceof Double ? Money.format((Double) value) : "");
            return this;
        }
    }

    /** The column headings. */
    private static final class HeaderRenderer extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(Theme.font(Font.BOLD, 12));
            setForeground(Theme.MUTED);
            setBackground(new Color(0xEEF3F0));
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
            Class<?> type = table.getColumnClass(column);
            setHorizontalAlignment(Double.class.equals(type) ? SwingConstants.RIGHT : SwingConstants.LEFT);
            return this;
        }
    }

    public DataTable(TableModel model) {
        super(model);
        setRowHeight(30);
        setShowVerticalLines(false);
        setShowHorizontalLines(false);
        setIntercellSpacing(new Dimension(0, 0));
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setSelectionBackground(Theme.SELECTION);
        setSelectionForeground(Theme.TEXT);
        setFillsViewportHeight(true);
        setAutoCreateRowSorter(true);
        setDefaultRenderer(Object.class, new CellRenderer());
        setDefaultRenderer(String.class, new CellRenderer());
        setDefaultRenderer(Double.class, new MoneyRenderer());
        getTableHeader().setDefaultRenderer(new HeaderRenderer());
        getTableHeader().setPreferredSize(new Dimension(10, 32));
        getTableHeader().setReorderingAllowed(false);
    }

    /** The row object under the selection, in model order (the table may be sorted). */
    public int selectedModelRow() {
        int view = getSelectedRow();
        return view < 0 ? -1 : convertRowIndexToModel(view);
    }

    /** Sets the widths of the columns, in pixels, in order. */
    public void setColumnWidths(int... widths) {
        for (int i = 0; i < widths.length && i < getColumnCount(); i++) {
            getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /** The table inside a scroll pane with a light border. */
    public JScrollPane inScrollPane() {
        JScrollPane pane = new JScrollPane(this);
        pane.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        pane.getViewport().setBackground(Color.WHITE);
        return pane;
    }

    /** A grey message such as "No employees match the search." for an empty table. */
    public static JLabel note(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.PLAIN, 12));
        label.setForeground(Theme.MUTED);
        return label;
    }
}
