package payroll.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import payroll.model.Employee;
import payroll.model.PayrollAdmin;
import payroll.model.Person;
import payroll.service.PayrollException;
import payroll.service.PayrollService;

/**
 * The sign-in window. The administrator goes to the full payroll window;
 * an employee goes to a window with only their own payslips.
 */
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final PayrollService service;
    private final JTextField username = Fields.text(20);
    private final JPasswordField password = Fields.password(20);
    private final JLabel error = new JLabel(" ");

    public LoginFrame(PayrollService service) {
        super("Employee Payroll Calculator - Sign in");
        this.service = service;
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                service.close();
                System.exit(0);
            }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.add(new BrandPanel(), BorderLayout.WEST);
        root.add(buildForm(), BorderLayout.CENTER);
        setContentPane(root);
        setSize(920, 580);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel buildForm() {
        JLabel heading = new JLabel("Sign in");
        heading.setFont(Theme.font(Font.BOLD, 26));
        heading.setForeground(Theme.TEXT);
        JLabel sub = new JLabel("Use your payroll account to continue.");
        sub.setFont(Theme.font(Font.PLAIN, 13));
        sub.setForeground(Theme.MUTED);

        JCheckBox show = new JCheckBox("Show password");
        show.setOpaque(false);
        char hidden = password.getEchoChar();
        show.addActionListener(e -> password.setEchoChar(show.isSelected() ? (char) 0 : hidden));

        error.setForeground(Theme.DANGER);
        error.setFont(Theme.font(Font.BOLD, 12));

        FlatButton signIn = new FlatButton("Sign in", FlatButton.Style.PRIMARY);
        signIn.addActionListener(e -> signIn());
        getRootPane().setDefaultButton(signIn);

        // A link-style button for employees who have no account yet.
        JButton register = new JButton("<html>New employee? <u>Create an account</u></html>");
        register.setFont(Theme.font(Font.PLAIN, 13));
        register.setForeground(Theme.PRIMARY_DARK);
        register.setContentAreaFilled(false);
        register.setBorderPainted(false);
        register.setFocusPainted(false);
        register.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        register.addActionListener(e -> openRegister());

        // A grey box with the sample accounts, so the program can be tried right away.
        JPanel hint = new JPanel(new GridLayout(4, 1, 0, 2));
        hint.setBackground(Theme.BACKGROUND);
        hint.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        JLabel h1 = new JLabel("Sample accounts");
        h1.setFont(Theme.font(Font.BOLD, 12));
        JLabel h2 = DataTable.note("Administrator:  admin  /  admin123");
        JLabel h3 = DataTable.note("Employees:  EMP-0001 to EMP-0006  /  welcome123");
        JLabel h4 = DataTable.note("Not registered yet:  EMP-0007, EMP-0008");
        hint.add(h1);
        hint.add(h2);
        hint.add(h3);
        hint.add(h4);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 4, 0);
        form.add(heading, c);
        c.insets = new Insets(0, 0, 24, 0);
        form.add(sub, c);
        c.insets = new Insets(0, 0, 6, 0);
        form.add(label("Username"), c);
        c.insets = new Insets(0, 0, 14, 0);
        form.add(username, c);
        c.insets = new Insets(0, 0, 6, 0);
        form.add(label("Password"), c);
        c.insets = new Insets(0, 0, 6, 0);
        form.add(password, c);
        form.add(show, c);
        c.insets = new Insets(4, 0, 8, 0);
        form.add(error, c);
        c.insets = new Insets(0, 0, 8, 0);
        form.add(signIn, c);
        c.insets = new Insets(0, 0, 16, 0);
        form.add(register, c);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(hint, c);

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Color.WHITE);
        form.setPreferredSize(new Dimension(340, form.getPreferredSize().height));
        outer.add(form);
        return outer;
    }

    private static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 13));
        l.setForeground(Theme.TEXT);
        return l;
    }

    /** Opens the registration form; afterwards the new username is filled in. */
    private void openRegister() {
        RegisterDialog dialog = new RegisterDialog(this, service);
        dialog.setVisible(true);
        if (dialog.getRegistered() != null) {
            username.setText(dialog.getRegistered().getEmployeeNo());
            password.setText("");
            error.setText(" ");
            Fields.markError(password, false);
            password.requestFocusInWindow();
        }
    }

    /** Checks the account and opens the right window for it. */
    private void signIn() {
        char[] typed = password.getPassword();
        try {
            Person person = service.signIn(username.getText(), typed);
            dispose();
            // Polymorphism: signIn() returns a Person; the window that opens
            // depends on its real class.
            if (person instanceof PayrollAdmin) {
                new AdminFrame(service, (PayrollAdmin) person).setVisible(true);
            } else {
                new EmployeeFrame(service, (Employee) person).setVisible(true);
            }
        } catch (PayrollException e) {
            error.setText(e.getMessage());
            Fields.markError(password, true);
            password.selectAll();
            password.requestFocusInWindow();
        } finally {
            Arrays.fill(typed, '\0');
        }
    }

    /** The green left half with the program's name and what it does. */
    private static final class BrandPanel extends JPanel {

        private static final long serialVersionUID = 1L;

        BrandPanel() {
            super(new BorderLayout());
            setPreferredSize(new Dimension(420, 10));
            setBorder(BorderFactory.createEmptyBorder(42, 40, 34, 36));
            setOpaque(false);

            JPanel words = new JPanel(new GridLayout(0, 1, 0, 6));
            words.setOpaque(false);
            JLabel title = new JLabel("<html>Employee Payroll<br>Calculator</html>");
            title.setFont(Theme.font(Font.BOLD, 30));
            title.setForeground(Color.WHITE);
            JLabel tag = new JLabel("<html>Compute pay, government contributions and withholding tax, "
                + "and keep every payslip in one place.</html>");
            tag.setFont(Theme.font(Font.PLAIN, 14));
            tag.setForeground(new Color(0xCDE8DA));
            words.add(title);
            words.add(tag);

            JPanel features = new JPanel(new GridLayout(3, 1, 0, 10));
            features.setOpaque(false);
            features.add(feature("Monthly, daily and hourly employees"));
            features.add(feature("SSS, PhilHealth, Pag-IBIG and BIR tax (2026)"));
            features.add(feature("Payslips saved in an SQLite database"));

            JPanel stack = new JPanel(new BorderLayout(0, 30));
            stack.setOpaque(false);
            stack.add(words, BorderLayout.NORTH);
            stack.add(features, BorderLayout.CENTER);
            JPanel logoRow = new JPanel(new BorderLayout());
            logoRow.setOpaque(false);
            logoRow.add(new AdminFrame.LogoMark(56), BorderLayout.WEST);
            JPanel all = new JPanel(new BorderLayout(0, 28));
            all.setOpaque(false);
            all.add(logoRow, BorderLayout.NORTH);
            all.add(stack, BorderLayout.CENTER);
            add(all, BorderLayout.NORTH);

            JLabel footer = new JLabel("Java Swing + SQLite \u00B7 OOP Final Project");
            footer.setFont(Theme.font(Font.PLAIN, 12));
            footer.setForeground(new Color(0x8FC2AB));
            add(footer, BorderLayout.SOUTH);
        }

        private static JLabel feature(String text) {
            JLabel l = new JLabel("\u2713  " + text);
            l.setFont(Theme.font(Font.PLAIN, 14));
            l.setForeground(Color.WHITE);
            l.setHorizontalAlignment(SwingConstants.LEFT);
            return l;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, new Color(0x0F3D33), getWidth(), getHeight(), new Color(0x1B6B50)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            // Two soft circles for decoration.
            g2.setColor(new Color(255, 255, 255, 18));
            g2.fillOval(getWidth() - 170, getHeight() - 230, 300, 300);
            g2.fillOval(-90, getHeight() - 120, 200, 200);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
