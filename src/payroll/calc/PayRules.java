package payroll.calc;

/**
 * The numbers the payroll uses that can change from year to year.
 *
 * The defaults are the 2026 Philippine rates:
 *  - SSS: employee pays 5% of the Monthly Salary Credit (MSC), which goes
 *    from P5,000 to P35,000 (SSS Circular 2024-006).
 *  - PhilHealth: premium is 5% of the monthly basic salary, shared equally,
 *    with a P10,000 floor and a P100,000 ceiling.
 *  - Pag-IBIG: employee pays 2% (1% if the pay is P1,500 or less) of pay up
 *    to the P10,000 Maximum Fund Salary (HDMF Circular 460).
 *  - Overtime: 25% more than the regular hourly rate (Labor Code, Art. 87).
 *
 * The administrator can change these in Settings. Each setter checks that
 * the new value is sensible before accepting it (encapsulation).
 */
public class PayRules {

    /** Regular working hours in one day. */
    public static final int HOURS_PER_DAY = 8;

    /** Pag-IBIG: pay at or below this amount uses the lower 1% rate. */
    public static final double PAGIBIG_LOW_PAY_LIMIT = 1500;

    /** Pag-IBIG: employee rate for pay of P1,500 or less. */
    public static final double PAGIBIG_LOW_RATE = 0.01;

    private double sssEmployeeRate = 0.05;
    private double sssMinCredit = 5000;
    private double sssMaxCredit = 35000;
    private double philHealthRate = 0.05;
    private double philHealthFloor = 10000;
    private double philHealthCeiling = 100000;
    private double pagIbigRate = 0.02;
    private double pagIbigMaxSalary = 10000;
    private int workingDaysPerMonth = 22;
    private double overtimeMultiplier = 1.25;

    /** A copy of this object, so a settings form can be edited and then cancelled. */
    public PayRules copy() {
        PayRules c = new PayRules();
        c.sssEmployeeRate = sssEmployeeRate;
        c.sssMinCredit = sssMinCredit;
        c.sssMaxCredit = sssMaxCredit;
        c.philHealthRate = philHealthRate;
        c.philHealthFloor = philHealthFloor;
        c.philHealthCeiling = philHealthCeiling;
        c.pagIbigRate = pagIbigRate;
        c.pagIbigMaxSalary = pagIbigMaxSalary;
        c.workingDaysPerMonth = workingDaysPerMonth;
        c.overtimeMultiplier = overtimeMultiplier;
        return c;
    }

    // ---- SSS ----

    public double getSssEmployeeRate() {
        return sssEmployeeRate;
    }

    public void setSssEmployeeRate(double rate) {
        this.sssEmployeeRate = checkRate("SSS employee rate", rate, 0.20);
    }

    public double getSssMinCredit() {
        return sssMinCredit;
    }

    public double getSssMaxCredit() {
        return sssMaxCredit;
    }

    /** Sets the lowest and highest Monthly Salary Credit together, so min is always below max. */
    public void setSssCreditRange(double min, double max) {
        checkRange("SSS salary credit", min, max);
        this.sssMinCredit = min;
        this.sssMaxCredit = max;
    }

    // ---- PhilHealth ----

    public double getPhilHealthRate() {
        return philHealthRate;
    }

    public void setPhilHealthRate(double rate) {
        this.philHealthRate = checkRate("PhilHealth premium rate", rate, 0.20);
    }

    public double getPhilHealthFloor() {
        return philHealthFloor;
    }

    public double getPhilHealthCeiling() {
        return philHealthCeiling;
    }

    public void setPhilHealthRange(double floor, double ceiling) {
        checkRange("PhilHealth salary", floor, ceiling);
        this.philHealthFloor = floor;
        this.philHealthCeiling = ceiling;
    }

    // ---- Pag-IBIG ----

    public double getPagIbigRate() {
        return pagIbigRate;
    }

    public void setPagIbigRate(double rate) {
        this.pagIbigRate = checkRate("Pag-IBIG employee rate", rate, 0.20);
    }

    public double getPagIbigMaxSalary() {
        return pagIbigMaxSalary;
    }

    public void setPagIbigMaxSalary(double amount) {
        if (amount <= 0 || amount > 1_000_000) {
            throw new IllegalArgumentException("Pag-IBIG maximum fund salary must be from 1 to 1,000,000.");
        }
        this.pagIbigMaxSalary = amount;
    }

    // ---- Work time ----

    public int getWorkingDaysPerMonth() {
        return workingDaysPerMonth;
    }

    public void setWorkingDaysPerMonth(int days) {
        if (days < 1 || days > 31) {
            throw new IllegalArgumentException("Working days per month must be from 1 to 31.");
        }
        this.workingDaysPerMonth = days;
    }

    public double getOvertimeMultiplier() {
        return overtimeMultiplier;
    }

    public void setOvertimeMultiplier(double multiplier) {
        if (multiplier < 1 || multiplier > 3) {
            throw new IllegalArgumentException("Overtime multiplier must be from 1.00 to 3.00.");
        }
        this.overtimeMultiplier = multiplier;
    }

    // ---- Checks shared by the setters ----

    private static double checkRate(String name, double rate, double max) {
        if (rate < 0 || rate > max) {
            throw new IllegalArgumentException(name + " must be from 0% to " + Math.round(max * 100) + "%.");
        }
        return rate;
    }

    private static void checkRange(String name, double low, double high) {
        if (low <= 0 || high <= 0) {
            throw new IllegalArgumentException(name + " amounts must be more than zero.");
        }
        if (low >= high) {
            throw new IllegalArgumentException(name + ": the lower amount must be less than the upper amount.");
        }
    }
}
