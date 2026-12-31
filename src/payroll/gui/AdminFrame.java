package payroll.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import payroll.model.Employee;
import payroll.model.PayrollAdmin;
import payroll.service.PayrollService;

/**
 * The administrator's main window: a green side menu on the left and the
 * open page on the right.
 */
public class AdminFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final PayrollService service;
    private final PayrollAdmin admin;
    private final List<Page> pages = new ArrayList<>();
    private final List<NavButton> buttons = new ArrayList<>();
    private final CardLayout cards = new CardLayout();
    private final JPanel pageArea = new JPanel(cards);
    private final JLabel title = new JLabel();
    private final JLabel subtitle = new JLabel();
    private final RunPayrollPage runPayroll;

    public AdminFrame(PayrollService service, PayrollAdmin admin) {
        super("Employee Payroll Calculator - " + admin.getFullName());
        this.service = service;
        this.admin = admin;
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                // Closing the main window ends the program and closes the database.
                service.close();
                System.exit(0);
            }
        });

        runPayroll = new RunPayrollPage(service, this);
        addPage(new DashboardPage(service, this), NavIcon.Kind.DASHBOARD);
        addPage(new EmployeesPage(service, this), NavIcon.Kind.EMPLOYEES);
        addPage(runPayroll, NavIcon.Kind.RUN_PAYROLL);
        addPage(new RecordsPage(service, this), NavIcon.Kind.RECORDS);
        addPage(new SettingsPage(service, this, admin), NavIcon.Kind.SETTINGS);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(), BorderLayout.CENTER);
        setContentPane(root);

        setMinimumSize(new Dimension(1180, 700));
        setSize(1280, 740);
        setLocationRelativeTo(null);
        showPage(0);
    }

    private void addPage(Page page, NavIcon.Kind icon) {
        pages.add(page);
        pageArea.add(page, page.getTitle());
        buttons.add(new NavButton(page.getTitle(), icon));
    }

    /** Opens a page by its position in the menu (0 = Dashboard). */
    public void showPage(int index) {
        Page page = pages.get(index);
        buttons.get(index).setSelected(true);
        title.setText(page.getTitle());
        subtitle.setText(page.getSubtitle());
        page.refresh();
        cards.show(pageArea, page.getTitle());
    }

    /** Opens Run Payroll with an employee already chosen (used by the dashboard). */
    public void runPayrollFor(Employee employee) {
        showPage(pages.indexOf(runPayroll));
        runPayroll.select(employee);
    }

    /** Closes this window and goes back to the sign-in window. */
    private void signOut() {
        dispose();
        new LoginFrame(service).setVisible(true);
    }

    // ---- Building the window ----

    private JComponent buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(230, 10));
        side.setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));

        // Logo and name at the top.
        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        brand.add(new LogoMark(42), BorderLayout.WEST);
        JPanel names = new JPanel(new GridLayout(2, 1));
        names.setOpaque(false);
        JLabel name = new JLabel("Payroll");
        name.setFont(Theme.font(Font.BOLD, 19));
        name.setForeground(Color.WHITE);
        JLabel tag = new JLabel("Calculator");
        tag.setFont(Theme.font(Font.PLAIN, 13));
        tag.setForeground(new Color(0x9CCBB6));
        names.add(name);
        names.add(tag);
        brand.add(names, BorderLayout.CENTER);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 4, 26, 0));
        side.add(brand, BorderLayout.NORTH);

        // The menu.
        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        JLabel section = new JLabel("MENU");
        section.setFont(Theme.font(Font.BOLD, 11));
        section.setForeground(new Color(0x7FB39C));
        section.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 0));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(section);
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < buttons.size(); i++) {
            final int index = i;
            NavButton b = buttons.get(i);
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.addActionListener(e -> showPage(index));
            group.add(b);
            menu.add(b);
            menu.add(Box.createVerticalStrut(4));
        }
        side.add(menu, BorderLayout.CENTER);

        // Who is signed in, and Sign out.
        JPanel user = new JPanel(new BorderLayout(0, 10));
        user.setOpaque(false);
        JLabel who = new JLabel("<html><b>" + admin.getFullName() + "</b><br>" + admin.getRoleLabel() + "</html>");
        who.setFont(Theme.font(Font.PLAIN, 12));
        who.setForeground(new Color(0xD7EDE3));
        who.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x2A5E50)),
            BorderFactory.createEmptyBorder(14, 16, 0, 0)));
        user.add(who, BorderLayout.NORTH);
        NavButton out = new NavButton("Sign out", NavIcon.Kind.SIGN_OUT);
        out.addActionListener(e -> signOut());
        user.add(out, BorderLayout.SOUTH);
        side.add(user, BorderLayout.SOUTH);
        return side;
    }

    private JComponent buildContent() {
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        title.setFont(Theme.font(Font.BOLD, 24));
        title.setForeground(Theme.TEXT);
        subtitle.setFont(Theme.font(Font.PLAIN, 13));
        subtitle.setForeground(Theme.MUTED);
        text.add(title);
        text.add(subtitle);
        header.add(text, BorderLayout.WEST);
        JLabel today = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH)));
        today.setFont(Theme.font(Font.PLAIN, 13));
        today.setForeground(Theme.MUTED);
        today.setHorizontalAlignment(SwingConstants.RIGHT);
        header.add(today, BorderLayout.EAST);

        pageArea.setOpaque(false);
        content.add(header, BorderLayout.NORTH);
        content.add(pageArea, BorderLayout.CENTER);
        return content;
    }

    /** The round logo with a peso sign, drawn with Java 2D. */
    static final class LogoMark extends JComponent {

        private static final long serialVersionUID = 1L;

        private final int size;

        LogoMark(int size) {
            this.size = size;
            setPreferredSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int y = (getHeight() - size) / 2;
            g2.setColor(Theme.ACCENT);
            g2.fillRoundRect(0, y, size, size, size / 3, size / 3);
            g2.setColor(Theme.SIDEBAR);
            g2.setFont(Theme.font(Font.BOLD, size * 0.58f));
            String peso = "\u20B1";
            int w = g2.getFontMetrics().stringWidth(peso);
            int base = y + (size + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(peso, (size - w) / 2, base);
            g2.dispose();
        }
    }
}
