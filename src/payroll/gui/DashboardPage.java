package payroll.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import payroll.calc.Money;
import payroll.data.PayslipDao.MonthTotal;
import payroll.model.Employee;
import payroll.model.PayPeriod;
import payroll.service.PayrollException;
import payroll.service.PayrollService;

/**
 * The first page after signing in: totals for this month, a chart of the
 * last months, and the employees who have not been paid yet this month.
 */
public class DashboardPage extends Page {

    private static final long serialVersionUID = 1L;

    private final StatCard employeesCard = new StatCard("Active employees");
    private final StatCard paidCard = new StatCard("Paid this month");
    private final StatCard grossCard = new StatCard("Gross pay this month");
    private final StatCard netCard = new StatCard("Net pay this month");
    private final MonthlyChart chart = new MonthlyChart();
    private final DefaultListModel<Employee> unpaidModel = new DefaultListModel<>();
    private final JList<Employee> unpaidList = new JList<>(unpaidModel);
    private final JLabel unpaidNote = DataTable.note(" ");
    private final JLabel chartTitle = new JLabel();
    private final FlatButton runButton = new FlatButton("Run payroll for selected", FlatButton.Style.PRIMARY);

    public DashboardPage(PayrollService service, AdminFrame frame) {
        super(service, frame);

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.add(employeesCard);
        stats.add(paidCard);
        stats.add(grossCard);
        stats.add(netCard);
        add(stats, BorderLayout.NORTH);

        // Chart card on the left.
        chartTitle.setFont(Theme.font(Font.PLAIN, 12));
        chartTitle.setForeground(Theme.MUTED);
        JPanel chartBox = new JPanel(new BorderLayout(0, 8));
        chartBox.setOpaque(false);
        chartBox.add(chartTitle, BorderLayout.NORTH);
        chartBox.add(chart, BorderLayout.CENTER);
        Card chartCard = new Card("Net pay released per month", chartBox);

        // "Still to be paid" card on the right.
        unpaidList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        unpaidList.setFixedCellHeight(46);
        unpaidList.setSelectionBackground(Theme.SELECTION);
        unpaidList.setCellRenderer(new UnpaidRenderer());
        unpaidList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    runSelected();
                }
            }
        });
        unpaidList.addListSelectionListener(e -> runButton.setEnabled(unpaidList.getSelectedValue() != null));
        JScrollPane listPane = new JScrollPane(unpaidList);
        listPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        runButton.addActionListener(e -> runSelected());
        JPanel unpaidBox = new JPanel(new BorderLayout(0, 10));
        unpaidBox.setOpaque(false);
        unpaidBox.add(unpaidNote, BorderLayout.NORTH);
        unpaidBox.add(listPane, BorderLayout.CENTER);
        unpaidBox.add(runButton, BorderLayout.SOUTH);
        Card unpaidCard = new Card("Still to be paid", unpaidBox);

        JPanel middle = new JPanel(new GridBagLayout());
        middle.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.weightx = 0.62;
        c.insets = new Insets(0, 0, 0, 16);
        middle.add(chartCard, c);
        c.weightx = 0.38;
        c.insets = new Insets(0, 0, 0, 0);
        middle.add(unpaidCard, c);
        add(middle, BorderLayout.CENTER);
    }

    @Override
    public String getTitle() {
        return "Dashboard";
    }

    @Override
    public String getSubtitle() {
        return PayPeriod.current().getLabel() + " payroll at a glance";
    }

    @Override
    public void refresh() {
        PayPeriod month = PayPeriod.current();
        try {
            int active = service.countActiveEmployees();
            List<MonthTotal> totals = service.monthTotals(month, 6);
            MonthTotal now = totals.get(totals.size() - 1);
            List<Employee> unpaid = service.unpaidEmployees(month);

            employeesCard.show(Integer.toString(active), "on the payroll");
            int expected = now.getCount() + unpaid.size();
            paidCard.show(now.getCount() + " of " + expected,
                unpaid.isEmpty() ? "everyone is paid for " + month.getLabel() : unpaid.size() + " still to be paid");
            grossCard.show(Money.peso(now.getGross()), "before deductions");
            netCard.show(Money.peso(now.getNet()), "take-home pay after deductions");
            chart.setMonths(totals);
            chartTitle.setText("Total net pay of all payslips each month (number of payslips in brackets)");

            unpaidModel.clear();
            for (Employee e : unpaid) {
                unpaidModel.addElement(e);
            }
            unpaidNote.setText(unpaid.isEmpty() ? "Everyone has been paid for " + month.getLabel() + "."
                : "Active employees with no payslip for " + month.getLabel() + ":");
            runButton.setEnabled(false);
            if (!unpaid.isEmpty()) {
                unpaidList.setSelectedIndex(0);
            }
        } catch (PayrollException e) {
            Dialogs.error(this, e.getMessage());
        }
    }

    private void runSelected() {
        Employee e = unpaidList.getSelectedValue();
        if (e != null) {
            frame.runPayrollFor(e);
        }
    }

    /** Shows each unpaid employee on two lines: name, then number and pay type. */
    private static final class UnpaidRenderer extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean selected, boolean focused) {
            super.getListCellRendererComponent(list, value, index, selected, false);
            Employee e = (Employee) value;
            setText("<html><b>" + e.getFullName() + "</b><br><span style='color:#5F6F68'>" + e.getEmployeeNo()
                + " \u00B7 " + e.getType().getLabel() + "</span></html>");
            setFont(Theme.font(Font.PLAIN, 13));
            setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
            return this;
        }
    }
}
