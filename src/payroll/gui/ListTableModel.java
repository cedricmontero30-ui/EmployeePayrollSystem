package payroll.gui;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

/**
 * A table model that shows a list of objects, one object per row.
 *
 * Abstraction and generics: the subclasses (EmployeeTableModel and
 * PayslipTableModel) only say what the columns are and what goes in each
 * cell; keeping the list and telling the table about changes is done here.
 *
 * @param <T> the kind of object in each row
 */
public abstract class ListTableModel<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final String[] columns;
    private final List<T> rows = new ArrayList<>();

    protected ListTableModel(String... columns) {
        this.columns = columns;
    }

    /** The value shown in one cell. */
    protected abstract Object cell(T row, int column);

    /** Replaces every row and redraws the table. */
    public void setRows(List<T> list) {
        rows.clear();
        rows.addAll(list);
        fireTableDataChanged();
    }

    public T getRow(int index) {
        return rows.get(index);
    }

    public List<T> getRows() {
        return new ArrayList<>(rows);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return cell(rows.get(rowIndex), columnIndex);
    }

    /** Amount columns hold Double values, so the table can line them up on the right. */
    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (rows.isEmpty()) {
            return Object.class;
        }
        Object value = getValueAt(0, columnIndex);
        return value == null ? Object.class : value.getClass();
    }

    /** No cell is edited inside the table: changes go through the forms. */
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }
}
