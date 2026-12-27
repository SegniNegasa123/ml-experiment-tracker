package mlet.gui;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTextField;

import mlet.exception.InvalidSettingException;

/**
 * A small box with a name and a number that the user can type.
 */
final class NumberBox extends RoundPanel {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final JLabel label;
    private final JTextField field;

    NumberBox(String name, String value) {
        super(new BorderLayout(), Theme.FIELD, Theme.LINE, 9);
        this.name = name;
        this.label = new JLabel(name);
        this.field = new JTextField(value, 3);

        label.setFont(Theme.sans(Font.PLAIN, 12));
        label.setForeground(Theme.MUTED);
        label.setLabelFor(field);

        field.setFont(Theme.sans(Font.BOLD, 17));
        field.setForeground(Theme.INK);
        field.setDisabledTextColor(Theme.OFF);
        field.setCaretColor(Theme.ORANGE);
        field.setSelectionColor(Theme.BRASS);
        field.setOpaque(false);
        field.setBorder(null);

        setBorder(BorderFactory.createEmptyBorder(7, 11, 7, 8));
        add(label, BorderLayout.NORTH);
        add(field, BorderLayout.CENTER);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        field.setEnabled(enabled);
        label.setForeground(enabled ? Theme.MUTED : Theme.OFF);
    }

    /** Reads a whole number that fits in an int, or explains what is wrong with it. */
    int readInt() throws InvalidSettingException {
        long value = readLong();
        if (value != (int) value) {
            throw new InvalidSettingException(name + " is too large.");
        }
        return (int) value;
    }

    /** Reads a whole number, or explains what is wrong with it. */
    long readLong() throws InvalidSettingException {
        try {
            return Long.parseLong(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new InvalidSettingException(name + " must be a whole number.");
        }
    }

    /** Reads a decimal number inside a range, or explains what is wrong with it. */
    double readDecimal(double min, double max) throws InvalidSettingException {
        double value;
        try {
            value = Double.parseDouble(field.getText().trim());
        } catch (NumberFormatException e) {
            value = Double.NaN;
        }
        if (!(value >= min && value <= max)) {
            throw new InvalidSettingException(
                    name + " must be a number from " + min + " to " + max + ".");
        }
        return value;
    }
}
