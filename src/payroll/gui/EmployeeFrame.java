package payroll.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import payroll.calc.Money;
import payroll.model.Employee;
import payroll.model.PayPeriod;
import payroll.model.Payslip;
import payroll.service.PayrollException;
import payroll.service.PayrollService;

/**
 * The window an employee sees after signing in: their own payslips only,
 * which they can view and print. Employees cannot change any pay data.
 */
public class EmployeeFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final PayrollService service;
    private final Employee employee;
    private final PayslipTableModel model = new PayslipTableModel(false);
    private final DataTable table = new DataTable(model);
    private final PayslipView view = new PayslipView();
    private final JLabel summary = DataTable.note(" ");
    private final FlatButton printButton = new FlatButton("Print payslip", FlatButton.Style.PRIMARY);

    public EmployeeFrame(PayrollService service, Employee employee) {
        super("Employee Payroll Calculator - " + employee.getFullName());
        this.service = service;
        this.employee = employee;
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                service.close();
                System.exit(0);
            }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        setContentPane(root);

        table.getSelectionModel().addListSelectionListener(e -> showSelected());
        printButton.addActionListener(e -> PayslipDialog.print(this, view));
        load();

        setMinimumSize(new Dimension(1080, 680));
        setSize(1120, 720);
        setLocationRelativeTo(null);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(Theme.SIDEBAR);
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        header.add(new AdminFrame.LogoMark(46), BorderLayout.WEST);

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        JLabel hello = new JLabel("Hello, " + employee.getFirstName() + "!");
        hello.setFont(Theme.font(Font.BOLD, 21));
        hello.setForeground(Color.WHITE);
        JLabel details = new JLabel(employee.getEmployeeNo() + " \u00B7 " + employee.getPosition() + " \u00B7 "
            + employee.getDepartment() + " \u00B7 " + employee.getType().getLabel());
        details.setFont(Theme.font(Font.PLAIN, 13));
        details.setForeground(new Color(0xBFE0D1));
        text.add(hello);
        text.add(details);
        header.add(text, BorderLayout.CENTER);

        FlatButton password = new FlatButton("Change password", FlatButton.Style.SECONDARY);
        FlatButton signOut = new FlatButton("Sign out", FlatButton.Style.SECONDARY);
        password.addActionListener(e -> new ChangePasswordDialog(this, service, employee).setVisible(true));
        signOut.addActionListener(e -> {
            dispose();
            new LoginFrame(service).setVisible(true);
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        buttons.setOpaque(false);
        buttons.add(password);
        buttons.add(signOut);
        header.add(buttons, BorderLayout.EAST);
        return header;
    }

    private JPanel buildBody() {
        table.setColumnWidths(125, 95, 95, 95);
        JPanel listBox = new JPanel(new BorderLayout(0, 10));
        listBox.setOpaque(false);
        listBox.add(table.inScrollPane(), BorderLayout.CENTER);
        listBox.add(summary, BorderLayout.SOUTH);
        Card listCard = new Card("My payslips", listBox);
        listCard.setPreferredSize(new Dimension(450, 10));

        view.setEmptyMessage("Choose a month on the left to see the payslip.");
        JPanel viewBox = new JPanel(new BorderLayout(0, 12));
        viewBox.setOpaque(false);
        viewBox.add(view, BorderLayout.CENTER);
        JPanel printRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        printRow.setOpaque(false);
        printRow.add(printButton);
        viewBox.add(printRow, BorderLayout.SOUTH);
        Card viewCard = new Card("Payslip", viewBox);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setBackground(Theme.BACKGROUND);
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        body.add(listCard, BorderLayout.WEST);
        body.add(viewCard, BorderLayout.CENTER);
        return body;
    }

    /** Loads this employee's payslips and adds up the net pay for this year. */
    private void load() {
        try {
            List<Payslip> list = service.payslipsOf(employee);
            model.setRows(list);
            int year = PayPeriod.current().getYear();
            double net = 0;
            int count = 0;
            for (Payslip p : list) {
                if (p.getPeriod().getYear() == year) {
                    net += p.getNetPay();
                    count++;
                }
            }
            summary.setText(list.isEmpty() ? "No payslips yet."
                : year + " so far: " + count + (count == 1 ? " payslip" : " payslips") + ", net pay "
                    + Money.peso(net));
            if (!list.isEmpty()) {
                table.setRowSelectionInterval(0, 0);
            }
        } catch (PayrollException e) {
            Dialogs.error(this, e.getMessage());
        }
        showSelected();
    }

    private void showSelected() {
        int row = table.selectedModelRow();
        view.setPayslip(row < 0 ? null : model.getRow(row), true);
        printButton.setEnabled(row >= 0);
    }
}
