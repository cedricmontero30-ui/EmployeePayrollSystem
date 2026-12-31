package payroll.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

import payroll.calc.Money;
import payroll.model.PayPeriod;
import payroll.model.Payslip;
import payroll.service.PayrollException;
import payroll.service.PayrollService;

/**
 * Every saved payslip, by month, with the totals, and Export to CSV.
 */
public class RecordsPage extends Page {

    private static final long serialVersionUID = 1L;

    private static final String ALL_MONTHS = "All months";

    private final JComboBox<Object> monthBox = Fields.combo(new JComboBox<>());
    private final HintTextField search = new HintTextField("Search by employee or department", 24);
    private final PayslipTableModel model = new PayslipTableModel(true);
    private final DataTable table = new DataTable(model);
    private final JLabel totals = new JLabel(" ");
    private final FlatButton viewButton = new FlatButton("View payslip", FlatButton.Style.PRIMARY);
    private final FlatButton deleteButton = new FlatButton("Delete", FlatButton.Style.DANGER);
    private final FlatButton exportButton = new FlatButton("Export CSV", FlatButton.Style.SECONDARY);
    private boolean loadingMonths;

    public RecordsPage(PayrollService service, AdminFrame frame) {
        super(service, frame);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(monthBox);
        filters.add(search);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(exportButton);
        actions.add(deleteButton);
        actions.add(viewButton);
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        table.setColumnWidths(120, 95, 180, 130, 110, 110, 110);
        totals.setFont(Theme.font(Font.BOLD, 13));
        totals.setForeground(Theme.TEXT);
        Card card = new Card();
        card.add(table.inScrollPane(), BorderLayout.CENTER);
        card.add(totals, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);

        monthBox.addActionListener(e -> {
            if (!loadingMonths) {
                load();
            }
        });
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                load();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                load();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                load();
            }
        });
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    viewSelected();
                }
            }
        });
        viewButton.addActionListener(e -> viewSelected());
        deleteButton.addActionListener(e -> deleteSelected());
        exportButton.addActionListener(e -> export());
    }

    @Override
    public String getTitle() {
        return "Payroll Records";
    }

    @Override
    public String getSubtitle() {
        return "Every saved payslip, with monthly totals";
    }

    /** Reloads the list of months (a new month may have been run), then the table. */
    @Override
    public void refresh() {
        Object keep = monthBox.getSelectedItem();
        loadingMonths = true;
        try {
            monthBox.removeAllItems();
            monthBox.addItem(ALL_MONTHS);
            List<PayPeriod> months = service.payrollMonths();
            for (PayPeriod p : months) {
                monthBox.addItem(p);
            }
            if (keep != null && (ALL_MONTHS.equals(keep) || months.contains(keep))) {
                monthBox.setSelectedItem(keep);
            } else if (!months.isEmpty()) {
                monthBox.setSelectedItem(months.get(0));
            }
        } catch (PayrollException e) {
            Dialogs.error(this, e.getMessage());
        } finally {
            loadingMonths = false;
        }
        load();
    }

    private void load() {
        Object item = monthBox.getSelectedItem();
        PayPeriod period = item instanceof PayPeriod ? (PayPeriod) item : null;
        try {
            List<Payslip> list = service.findPayslips(period, search.getText());
            model.setRows(list);
            double gross = 0;
            double deductions = 0;
            double net = 0;
            for (Payslip p : list) {
                gross += p.getGrossPay();
                deductions += p.getTotalDeductions();
                net += p.getNetPay();
            }
            totals.setText(list.isEmpty() ? "No payslips found."
                : list.size() + (list.size() == 1 ? " payslip" : " payslips") + "      Gross " + Money.peso(gross)
                    + "      Deductions " + Money.peso(deductions) + "      Net pay " + Money.peso(net));
        } catch (PayrollException e) {
            Dialogs.error(this, e.getMessage());
        }
        updateButtons();
    }

    private void updateButtons() {
        boolean one = table.getSelectedRow() >= 0;
        viewButton.setEnabled(one);
        deleteButton.setEnabled(one);
        exportButton.setEnabled(model.getRowCount() > 0);
    }

    private Payslip selected() {
        int row = table.selectedModelRow();
        return row < 0 ? null : model.getRow(row);
    }

    private void viewSelected() {
        Payslip p = selected();
        if (p != null) {
            new PayslipDialog(SwingUtilities.getWindowAncestor(this), p).setVisible(true);
        }
    }

    private void deleteSelected() {
        Payslip p = selected();
        if (p == null) {
            return;
        }
        if (!Dialogs.confirm(this, "Delete the payslip of " + p.getEmployeeName() + " for "
                + p.getPeriod().getLabel() + "?\nThe month can then be run again for this employee.", "Delete")) {
            return;
        }
        try {
            service.deletePayslip(p);
            refresh();
        } catch (PayrollException e) {
            Dialogs.error(this, e.getMessage());
        }
    }

    /** Saves the rows now in the table (with the current filter) as a CSV file. */
    private void export() {
        Object item = monthBox.getSelectedItem();
        String name = item instanceof PayPeriod
            ? "payroll-" + ((PayPeriod) item).getYear() + "-" + String.format("%02d", ((PayPeriod) item).getMonth())
            : "payroll-all-months";
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export payroll records");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV file (opens in Excel)", "csv"));
        chooser.setSelectedFile(new File(name + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        if (file.exists() && !Dialogs.confirm(this, file.getName() + " already exists. Replace it?", "Replace")) {
            return;
        }
        try {
            service.exportCsv(model.getRows(), file);
            Dialogs.info(this, "Saved " + model.getRowCount() + " payslips to\n" + file.getAbsolutePath());
        } catch (PayrollException e) {
            Dialogs.error(this, e.getMessage());
        }
    }
}
