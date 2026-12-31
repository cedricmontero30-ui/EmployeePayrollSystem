package payroll.gui;

import payroll.model.Payslip;

/**
 * The columns of the payroll records table. The employee page uses a shorter
 * version without the employee's name.
 */
public class PayslipTableModel extends ListTableModel<Payslip> {

    private static final long serialVersionUID = 1L;

    private final boolean showEmployee;

    /** @param showEmployee false on the employee's own page, where every row is the same person */
    public PayslipTableModel(boolean showEmployee) {
        super(showEmployee
            ? new String[] {"Month", "Employee No", "Employee", "Department", "Gross pay", "Deductions", "Net pay"}
            : new String[] {"Month", "Gross pay", "Deductions", "Net pay"});
        this.showEmployee = showEmployee;
    }

    @Override
    protected Object cell(Payslip p, int column) {
        if (!showEmployee) {
            switch (column) {
                case 0:
                    return p.getPeriod().getLabel();
                case 1:
                    return p.getGrossPay();
                case 2:
                    return p.getTotalDeductions();
                default:
                    return p.getNetPay();
            }
        }
        switch (column) {
            case 0:
                return p.getPeriod().getLabel();
            case 1:
                return p.getEmployeeNo();
            case 2:
                return p.getEmployeeName();
            case 3:
                return p.getDepartment();
            case 4:
                return p.getGrossPay();
            case 5:
                return p.getTotalDeductions();
            default:
                return p.getNetPay();
        }
    }
}
