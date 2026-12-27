package mlet.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JToggleButton;

/**
 * A key with a title and a short detail, used to choose a dataset or a model.
 */
final class KeyButton extends JToggleButton {
    private static final long serialVersionUID = 1L;
    private static final int RADIUS = 11;

    private final String detail;

    KeyButton(String title, String detail) {
        super(title);
        this.detail = detail;
        setPreferredSize(new Dimension(130, 52));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        Theme.trackKeyboardFocus(this);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        getAccessibleContext().setAccessibleDescription(detail);
    }

    /** Keeps the full height when the window is small. */
    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int width = getWidth();
        int height = getHeight();
        boolean chosen = isSelected();

        if (chosen) {
            Theme.fill(g2, Theme.TEAL, 0, 0, width, height, RADIUS);
        } else {
            Color edge = getModel().isRollover() ? Theme.MUTED : Theme.LINE;
            Theme.fill(g2, edge, 0, 0, width, height, RADIUS);
            Theme.fill(g2, Theme.TEAL, 0, 0, RADIUS * 2, height, RADIUS);
            Theme.fill(g2, edge, 4, 0, width - 4, height, RADIUS);
            Theme.fill(g2, Color.WHITE, 4, 1, width - 5, height - 2, RADIUS);
        }

        g2.setFont(Theme.sans(Font.BOLD, 15));
        g2.setColor(chosen ? Color.WHITE : Theme.INK);
        g2.drawString(getText(), 15, height / 2 - 3);
        g2.setFont(Theme.sans(Font.PLAIN, 12));
        g2.setColor(chosen ? Theme.BRASS : Theme.MUTED);
        g2.drawString(detail, 15, height / 2 + 15);

        Theme.focusRing(g2, this, RADIUS);
        g2.dispose();
    }
}
