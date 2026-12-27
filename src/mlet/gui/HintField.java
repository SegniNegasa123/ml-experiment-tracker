package mlet.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.JTextField;

/**
 * A rounded text field that shows a hint while it is empty.
 */
final class HintField extends JTextField {
    private static final long serialVersionUID = 1L;
    private static final int RADIUS = 9;

    private final String hint;
    private final Color fill;
    private final Color edge;
    private final Color hintColor;

    HintField(String hint, Color fill, Color edge, Color textColor, Color hintColor) {
        this.hint = hint;
        this.fill = fill;
        this.edge = edge;
        this.hintColor = hintColor;
        setFont(Theme.sans(Font.PLAIN, 14));
        setForeground(textColor);
        setCaretColor(Theme.ORANGE);
        setSelectionColor(Theme.BRASS);
        setSelectedTextColor(Theme.INK);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        getAccessibleContext().setAccessibleName(hint);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        Theme.fill(g2, edge, 0, 0, getWidth(), getHeight(), RADIUS);
        Theme.fill(g2, fill, 1, 1, getWidth() - 2, getHeight() - 2, RADIUS);
        if (getText().isEmpty()) {
            g2.setFont(getFont());
            g2.setColor(hintColor);
            FontMetrics metrics = g2.getFontMetrics();
            g2.drawString(hint, 12,
                    (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
