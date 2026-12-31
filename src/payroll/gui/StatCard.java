package payroll.gui;

import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * A dashboard card with a small label, a large number and a note, for
 * example "Active employees / 8 / on the payroll".
 *
 * Inheritance: a StatCard is a Card, so it gets the rounded white look.
 */
public class StatCard extends Card {

    private static final long serialVersionUID = 1L;

    private final JLabel value = new JLabel("-");
    private final JLabel note = new JLabel(" ");

    public StatCard(String label) {
        JPanel lines = new JPanel(new GridLayout(3, 1, 0, 2));
        lines.setOpaque(false);
        JLabel title = new JLabel(label);
        title.setFont(Theme.font(Font.PLAIN, 13));
        title.setForeground(Theme.MUTED);
        value.setFont(Theme.font(Font.BOLD, 24));
        value.setForeground(Theme.TEXT);
        note.setFont(Theme.font(Font.PLAIN, 12));
        note.setForeground(Theme.PRIMARY_DARK);
        lines.add(title);
        lines.add(value);
        lines.add(note);
        add(lines);
    }

    /** Changes the big number and the note under it. */
    public void show(String valueText, String noteText) {
        value.setText(valueText);
        note.setText(noteText);
    }
}
