package payroll.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

import payroll.model.Payslip;

/**
 * A window that shows one saved payslip, with a Print button.
 */
public class PayslipDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    public PayslipDialog(Window owner, Payslip payslip) {
        super(owner, "Payslip - " + payslip.getEmployeeName() + ", " + payslip.getPeriod().getLabel(),
            ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        PayslipView view = new PayslipView();
        view.setPayslip(payslip, true);

        FlatButton print = new FlatButton("Print", FlatButton.Style.SECONDARY);
        FlatButton close = new FlatButton("Close", FlatButton.Style.PRIMARY);
        print.addActionListener(e -> print(this, view));
        close.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(close);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(print);
        buttons.add(close);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 16, 18));
        root.add(view, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** Opens the printer window and prints the payslip shown in the view. */
    static void print(Component parent, PayslipView view) {
        if (view.getPayslip() == null) {
            return;
        }
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Payslip " + view.getPayslip().getEmployeeNo());
        job.setPrintable(view);
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException e) {
                Dialogs.error(parent, "The payslip could not be printed: " + e.getMessage());
            }
        }
    }
}
