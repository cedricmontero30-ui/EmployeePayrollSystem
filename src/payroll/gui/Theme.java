package payroll.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;

/**
 * The colours and fonts of the program.
 *
 * Inheritance: Theme extends Swing's DefaultMetalTheme and overrides the
 * methods that give the colours and fonts, so every standard Swing control
 * (combo boxes, check boxes, scroll bars) picks up the same green look.
 */
public class Theme extends DefaultMetalTheme {

    // ---- Palette ----
    public static final Color SIDEBAR = new Color(0x0F3D33);
    public static final Color SIDEBAR_HOVER = new Color(0x18574A);
    public static final Color SIDEBAR_SELECTED = new Color(0x1F7A63);
    public static final Color PRIMARY = new Color(0x15803D);
    public static final Color PRIMARY_DARK = new Color(0x116A33);
    public static final Color PRIMARY_LIGHT = new Color(0xE3F4E8);
    public static final Color ACCENT = new Color(0xF2B33D);
    public static final Color BACKGROUND = new Color(0xF3F6F4);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xD9E2DC);
    public static final Color TEXT = new Color(0x1C2B25);
    public static final Color MUTED = new Color(0x5F6F68);
    public static final Color DANGER = new Color(0xC0392B);
    public static final Color DANGER_LIGHT = new Color(0xFDECEA);
    public static final Color WARNING_LIGHT = new Color(0xFFF4DB);
    public static final Color ROW_STRIPE = new Color(0xF7FAF8);
    public static final Color SELECTION = new Color(0xCDEBD6);

    /** The font family used everywhere. Picked once, when the program starts. */
    private static String family = "SansSerif";

    /** Sets up the look and feel. Call once, before any window is made. */
    public static void install() {
        family = pickFamily();
        MetalLookAndFeel.setCurrentTheme(new Theme());
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            // Metal is part of every Java installation, so this should not happen.
        }
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(BORDER));
        UIManager.put("ComboBox.selectionBackground", SELECTION);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("ToolTip.background", new ColorUIResource(TEXT));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(4, 8, 4, 8));
    }

    /**
     * The first installed font that can show the peso sign: Segoe UI on
     * Windows, then common fonts on other systems.
     */
    private static String pickFamily() {
        List<String> installed = Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String name : new String[] {"Segoe UI", "Inter", "Noto Sans", "DejaVu Sans"}) {
            if (installed.contains(name) && new Font(name, Font.PLAIN, 12).canDisplay('\u20B1')) {
                return name;
            }
        }
        return "SansSerif";
    }

    /** A font of the program's family, for example font(Font.BOLD, 20). */
    public static Font font(int style, float size) {
        return new Font(family, style, Math.round(size));
    }

    // ---- What Metal asks the theme for ----

    @Override
    public String getName() {
        return "Payroll Green";
    }

    @Override
    protected ColorUIResource getPrimary1() {
        return new ColorUIResource(PRIMARY_DARK);
    }

    @Override
    protected ColorUIResource getPrimary2() {
        return new ColorUIResource(new Color(0x9ED2AE));
    }

    @Override
    protected ColorUIResource getPrimary3() {
        return new ColorUIResource(SELECTION);
    }

    @Override
    protected ColorUIResource getSecondary1() {
        return new ColorUIResource(new Color(0xA9B8B0));
    }

    @Override
    protected ColorUIResource getSecondary2() {
        return new ColorUIResource(BORDER);
    }

    @Override
    protected ColorUIResource getSecondary3() {
        return new ColorUIResource(BACKGROUND);
    }

    @Override
    public ColorUIResource getControlTextColor() {
        return new ColorUIResource(TEXT);
    }

    @Override
    public ColorUIResource getUserTextColor() {
        return new ColorUIResource(TEXT);
    }

    @Override
    public FontUIResource getControlTextFont() {
        return new FontUIResource(font(Font.PLAIN, 13));
    }

    @Override
    public FontUIResource getSystemTextFont() {
        return new FontUIResource(font(Font.PLAIN, 13));
    }

    @Override
    public FontUIResource getUserTextFont() {
        return new FontUIResource(font(Font.PLAIN, 13));
    }

    @Override
    public FontUIResource getMenuTextFont() {
        return new FontUIResource(font(Font.PLAIN, 13));
    }

    @Override
    public FontUIResource getWindowTitleFont() {
        return new FontUIResource(font(Font.BOLD, 13));
    }

    @Override
    public FontUIResource getSubTextFont() {
        return new FontUIResource(font(Font.PLAIN, 11));
    }
}
