package payroll;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import payroll.gui.LoginFrame;
import payroll.gui.Theme;
import payroll.service.PayrollException;
import payroll.service.PayrollService;

/**
 * Starts the Employee Payroll Calculator.
 *
 * Run this class in Eclipse (Run As > Java Application), or run
 * dist/EmployeePayrollSystem.jar.
 */
public final class Main {

    private Main() {
        // Only the main method.
    }

    public static void main(String[] args) {
        // Swing windows must be made on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            try {
                PayrollService service = PayrollService.open();
                new LoginFrame(service).setVisible(true);
            } catch (PayrollException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Employee Payroll Calculator",
                    JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
