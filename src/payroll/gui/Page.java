package payroll.gui;

import java.awt.BorderLayout;

import javax.swing.JPanel;

import payroll.service.PayrollService;

/**
 * One page of the administrator's window (Dashboard, Employees, and so on).
 *
 * Abstraction and polymorphism: AdminFrame keeps every page as a Page and
 * calls getTitle(), getSubtitle() and refresh() without knowing which page
 * it is. Each page overrides them with its own text and its own way of
 * reloading data from the database.
 */
public abstract class Page extends JPanel {

    private static final long serialVersionUID = 1L;

    protected final PayrollService service;
    protected final AdminFrame frame;

    protected Page(PayrollService service, AdminFrame frame) {
        super(new BorderLayout(0, 16));
        this.service = service;
        this.frame = frame;
        setOpaque(false);
    }

    /** The big heading at the top of the window. */
    public abstract String getTitle();

    /** The grey line under the heading. */
    public abstract String getSubtitle();

    /** Reloads what the page shows. Called every time the page is opened. */
    public abstract void refresh();
}
