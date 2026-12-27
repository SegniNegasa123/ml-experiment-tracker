package mlet.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * A rounded button with one color, used for actions and for the two tabs.
 */
final class PillButton extends JButton {
    private static final long serialVersionUID = 1L;

    private final int radius;
    private Color fill;

    PillButton(String text, Color fill, Color textColor, int radius) {
        super(text);
        this.fill = fill;
        this.radius = radius;
        setForeground(textColor);
        setContentAreaFilled(false);
        setFocusPainted(false);
        Theme.trackKeyboardFocus(this);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.sans(Font.BOLD, 14));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
    }

    /** Changes both colors, for example when a tab is chosen. */
    void setColors(Color newFill, Color textColor) {
        fill = newFill;
        setForeground(textColor);
        repaint();
    }

    /** Keeps the full height when the window is small. */
    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        Color shown = fill;
        if (!isEnabled()) {
            shown = Theme.STAGE_DARK;
        } else if (getModel().isPressed()) {
            shown = fill.darker();
        } else if (getModel().isRollover() && fill.equals(Theme.ORANGE)) {
            shown = new Color(0xF06A3E);
        }
        Theme.fill(g2, shown, 0, 0, getWidth(), getHeight(), radius);

        g2.setFont(getFont());
        g2.setColor(isEnabled() ? getForeground() : Theme.STAGE_MUTED);
        FontMetrics metrics = g2.getFontMetrics();
        g2.drawString(getText(), (getWidth() - metrics.stringWidth(getText())) / 2,
                (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());

        Theme.focusRing(g2, this, radius);
        g2.dispose();
    }
}
