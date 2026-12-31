package payroll.model;

/**
 * How an employee is paid. Each type has its own wording for the rate and
 * for the number the payroll officer enters each month.
 */
public enum EmployeeType {

    MONTHLY("Monthly-paid", "Monthly", "Monthly salary", "Days absent"),
    DAILY("Daily-paid", "Daily", "Daily rate", "Days worked"),
    HOURLY("Hourly (part-time)", "Hourly", "Hourly rate", "Hours worked");

    private final String label;
    private final String shortLabel;
    private final String rateLabel;
    private final String unitLabel;

    EmployeeType(String label, String shortLabel, String rateLabel, String unitLabel) {
        this.label = label;
        this.shortLabel = shortLabel;
        this.rateLabel = rateLabel;
        this.unitLabel = unitLabel;
    }

    /** Name shown in tables and lists. */
    public String getLabel() {
        return label;
    }

    /** A one-word name for narrow table columns, for example "Daily". */
    public String getShortLabel() {
        return shortLabel;
    }

    /** What the rate means for this type, for example "Daily rate". */
    public String getRateLabel() {
        return rateLabel;
    }

    /** What the payroll officer enters each period, for example "Days worked". */
    public String getUnitLabel() {
        return unitLabel;
    }

    @Override
    public String toString() {
        return label;
    }
}
