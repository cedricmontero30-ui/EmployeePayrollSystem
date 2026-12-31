package payroll.calc;

import payroll.model.Earnings;

/**
 * A government contribution taken from the employee's pay.
 *
 * Abstraction and polymorphism: the calculator calls employeeShare() on each
 * Contribution object in the same way. SSS, PhilHealth and Pag-IBIG each
 * override it with their own rule, and each one picks which part of the pay
 * it is based on. Adding another contribution only means one more subclass.
 */
public abstract class Contribution {

    private final String name;

    protected Contribution(String name) {
        this.name = name;
    }

    /** For example "SSS". */
    public String getName() {
        return name;
    }

    /** The amount taken from the employee for a month with these earnings. */
    public abstract double employeeShare(Earnings pay, PayRules rules);

    /** Keeps a value between a lower and an upper limit. */
    protected static double clamp(double value, double low, double high) {
        return Math.max(low, Math.min(high, value));
    }
}
