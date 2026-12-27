package mlet.gui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;

import javax.swing.JPanel;

/**
 * A panel with rounded corners and an optional thin edge.
 */
class RoundPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final Color fill;
    private final Color edge;
    private final int radius;

    RoundPanel(LayoutManager layout, Color fill, Color edge, int radius) {
        super(layout);
        this.fill = fill;
        this.edge = edge;
        this.radius = radius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        Theme.fill(g2, edge, 0, 0, getWidth(), getHeight(), radius);
        Theme.fill(g2, fill, 1, 1, getWidth() - 2, getHeight() - 2, radius);
        g2.dispose();
    }
}
