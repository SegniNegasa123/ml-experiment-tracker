package mlet.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Arrays;
import java.util.List;

import javax.swing.JComponent;

/**
 * Colors, fonts and drawing helpers shared by the whole window.
 */
final class Theme {

    static final Color PAPER = new Color(0xF4EFE6);
    static final Color CARD = new Color(0xFBF8F2);
    static final Color FIELD = new Color(0xF3EEE4);
    static final Color LINE = new Color(0xE2D9C8);
    static final Color INK = new Color(0x1B1F24);
    static final Color MUTED = new Color(0x6F6A60);
    static final Color OFF = new Color(0xB9AF9D);
    static final Color ORANGE = new Color(0xE8582B);
    static final Color TEAL = new Color(0x0F5257);
    static final Color BRASS = new Color(0xF2B33D);
    static final Color STAGE = new Color(0x1D4448);
    static final Color STAGE_DARK = new Color(0x143437);
    static final Color STAGE_MUTED = new Color(0xA9C4C0);

    private static final String BY_KEYBOARD = "mlet.focusedByKeyboard";

    private static final List<String> INSTALLED = Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
    private static final String SANS = firstInstalled(Font.SANS_SERIF, "Segoe UI", "Inter");
    private static final String SERIF = firstInstalled(
            Font.SERIF, "Palatino Linotype", "Georgia", "TeX Gyre Pagella");

    private Theme() {
        // Utility class
    }

    static Font sans(int style, int size) {
        return new Font(SANS, style, size);
    }

    static Font serif(int size) {
        return new Font(SERIF, Font.BOLD, size);
    }

    /** Returns a copy of the graphics object with smooth shapes and text. */
    static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    /** Fills a rounded rectangle. */
    static void fill(Graphics2D g, Color color, int x, int y, int width, int height, int radius) {
        g.setColor(color);
        g.fillRoundRect(x, y, width, height, radius * 2, radius * 2);
    }

    /** Remembers if a control got the focus from the keyboard and not from a click. */
    static void trackKeyboardFocus(JComponent control) {
        control.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                control.putClientProperty(BY_KEYBOARD,
                        e.getCause().name().startsWith("TRAVERSAL"));
            }
        });
    }

    /** Draws a brass outline around a control that was reached with the keyboard. */
    static void focusRing(Graphics2D g, JComponent control, int radius) {
        if (!control.isFocusOwner()
                || !Boolean.TRUE.equals(control.getClientProperty(BY_KEYBOARD))) {
            return;
        }
        g.setColor(BRASS);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(1, 1, control.getWidth() - 3, control.getHeight() - 3,
                radius * 2, radius * 2);
    }

    /** Draws the logo: an orange square with a teal square behind it. */
    static void logo(Graphics2D g, int x, int y, int size) {
        int offset = Math.round(size * 0.43f);
        int radius = Math.max(2, size / 5);
        fill(g, TEAL, x + offset, y + offset, size, size, radius);
        fill(g, ORANGE, x, y, size, size, radius);
    }

    private static String firstInstalled(String fallback, String... names) {
        for (String name : names) {
            if (INSTALLED.contains(name)) {
                return name;
            }
        }
        return fallback;
    }
}
