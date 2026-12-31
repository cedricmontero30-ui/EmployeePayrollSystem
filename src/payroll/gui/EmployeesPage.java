package payroll.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import payroll.model.Employee;
import payroll.model.EmployeeType;
import payroll.service.PayrollException;
import payroll.service.PayrollService;

/**
 * The list of employees, with Add, Edit and Delete (the CRUD of the system).
 */
public class EmployeesPage extends Page {

    private static final long serialVersionUID = 1L;

    private static final String ALL_TYPES = "All pay types";

    private final HintTextField search = new HintTextField("Search employees", 17);
    private final JComboBox<Object> typeFilter = Fields.combo(new JComboBox<>());
    private final JCheckBox showInactive = new JCheckBox("Show inactive");
    private final EmployeeTableModel model = new EmployeeTableModel();
    private final DataTable table = new DataTable(model);
    private final JLabel count = DataTable.note(" ");
    private final FlatButton editButton = new FlatButton("Edit", FlatButton.Style.SECONDARY);
    private final FlatButton deleteButton = new FlatButton("Delete", FlatButton.Style.DANGER);
    private final FlatButton resetButton = new FlatButton("Reset account", FlatButton.Style.SECONDARY);

    public EmployeesPage(PayrollService service, AdminFrame frame) {
        super(service, frame);

        typeFilter.addItem(ALL_TYPES);
        for (EmployeeType t : EmployeeType.values()) {
            typeFilter.addItem(t);
        }
        showInactive.setOpaque(false);

        // Search, filter and buttons above the table.
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(search);
        filters.add(typeFilter);
        filters.add(showInactive);
        FlatButton addButton = new FlatButton("+ Add employee", FlatButton.Style.PRIMARY);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(resetButton);
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(addButton);
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        table.setColumnWidths(95, 125, 70, 85, 160, 140, 95, 95, 65);
        Card card = new Card();
        card.add(table.inScrollPane(), BorderLayout.CENTER);
        card.add(count, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);

        // Typing in the search box filters the table straight away.
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });
        typeFilter.addActionListener(e -> refresh());
        showInactive.addActionListener(e -> refresh());
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    edit();
                }
            }
        });
        addButton.addActionListener(e -> add());
        editButton.addActionListener(e -> edit());
        deleteButton.addActionListener(e -> delete());
        resetButton.addActionListener(e -> resetAccount());
        resetButton.setToolTipText("Delete the employee's sign-in account so they can register again");
    }

    @Override
    public String getTitle() {
        return "Employees";
    }

    @Override
    public String getSubtitle() {
        return "Add, edit or remove the people on the payroll";
    }

    @Override
    public void refresh() {
        Object selectedType = typeFilter.getSelectedItem();
        EmployeeType type = selectedType instanceof EmployeeType ? (EmployeeType) selectedType : null;
        try {
            List<Employee> list = service.findEmployees(search.getText(), type, !showInactive.isSelected());
            model.setRegistered(service.registeredEmployeeIds());
            model.setRows(list);
            count.setText(list.isEmpty() ? "No employees match the search."
                : list.size() + (list.size() == 1 ? " employee" : " employees")
                    + " \u00B7 double-click a row to edit it");
        } catch (PayrollException e) {
            Dialogs.error(this, e.getMessage());
        }
        updateButtons();
    }

    private void updateButtons() {
        boolean one = table.getSelectedRow() >= 0;
        editButton.setEnabled(one);
        deleteButton.setEnabled(one);
        resetButton.setEnabled(one && model.isRegistered(selected()));
    }

    private Employee selected() {
        int row = table.selectedModelRow();
        return row < 0 ? null : model.getRow(row);
    }

    // ---- Create ----

    private void add() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        EmployeeDialog dialog = new EmployeeDialog(owner, service, null);
        dialog.setVisible(true);
        if (dialog.getSaved() != null) {
            Employee e = dialog.getSaved();
            refresh();
            Dialogs.info(this, e.getFullName() + " was added as " + e.getEmployeeNo() + ".\n\n"
                + "To see their payslips, the employee presses \"Create an account\" on the sign-in"
                + " window and enters " + e.getEmployeeNo() + ", their last name and the date hired ("
                + e.getDateHired() + ").");
        }
    }

    // ---- Update ----

    private void edit() {
        Employee e = selected();
        if (e == null) {
            return;
        }
        EmployeeDialog dialog = new EmployeeDialog(SwingUtilities.getWindowAncestor(this), service, e);
        dialog.setVisible(true);
        if (dialog.getSaved() != null) {
            refresh();
        }
    }

    // ---- Reset an account (for a forgotten password) ----

    private void resetAccount() {
        Employee e = selected();
        if (e == null) {
            return;
        }
        if (!Dialogs.confirm(this, "Reset the sign-in account of " + e.getFullName() + "?\n"
                + "The account is deleted, so the employee can register again with a new password."
                + " Payslips are not affected.", "Reset")) {
            return;
        }
        try {
            service.resetAccount(e);
            refresh();
        } catch (PayrollException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    // ---- Delete ----

    private void delete() {
        Employee e = selected();
        if (e == null) {
            return;
        }
        if (!Dialogs.confirm(this, "Delete " + e.getFullName() + " (" + e.getEmployeeNo() + ")?\n"
                + "This also removes the employee's sign-in account.", "Delete")) {
            return;
        }
        try {
            service.deleteEmployee(e);
            refresh();
        } catch (PayrollException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }
}
