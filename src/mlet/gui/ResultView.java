package mlet.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import mlet.tracker.Experiment;
import mlet.tracker.ExperimentText;
import mlet.tracker.Metrics;

/**
 * Shows the scores, the details and the confusion matrix of one experiment.
 */
final class ResultView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int PAD = 30;
    private static final int GAP = 8;

    private transient Experiment experiment;

    ResultView() {
        setOpaque(false);
    }

    /** Changes the experiment that is shown. */
    void show(Experiment newExperiment) {
        experiment = newExperiment;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        if (experiment == null) {
            text(g2, "Choose a dataset and a model, then run.",
                    Theme.serif(26), Theme.PAPER, PAD, 42);
            drawMatrix(g2, new String[] {"", "", ""}, null, 78);
        } else {
            drawExperiment(g2, experiment);
        }
        g2.dispose();
    }

    private void drawExperiment(Graphics2D g2, Experiment shown) {
        Metrics metrics = shown.getMetrics();
        text(g2, metrics.hasConfusionMatrix()
                        ? metrics.getCorrectCount() + " of " + metrics.getTotalCount() + " correct"
                        : "Accuracy " + ExperimentText.metric(metrics.getAccuracy()),
                Theme.serif(40), Theme.PAPER, PAD, 46);

        String parameters = ExperimentText.parameters(shown);
        text(g2, "Experiment " + shown.getId() + ": " + shown.getDatasetName() + ", "
                        + shown.getModelName() + (parameters.isEmpty() ? "" : ", " + parameters)
                        + ", split " + shown.getSplitRatio() + ", seed " + shown.getSeed(),
                Theme.sans(Font.PLAIN, 15), Theme.PAPER, PAD, 76);
        text(g2, ExperimentText.dateTime(shown) + ", trained in "
                        + ExperimentText.trainingTime(shown)
                        + (shown.getNotes().isEmpty() ? "" : ". Notes: " + shown.getNotes()),
                Theme.sans(Font.PLAIN, 14), Theme.STAGE_MUTED, PAD, 98);

        String[] names = {"Accuracy", "Precision", "Recall", "F1-score"};
        double[] values = {metrics.getAccuracy(), metrics.getPrecision(),
            metrics.getRecall(), metrics.getF1()};
        int step = Math.min(150, (getWidth() - 2 * PAD) / names.length);
        for (int i = 0; i < names.length; i++) {
            int x = PAD + i * step;
            text(g2, names[i], Theme.sans(Font.PLAIN, 13), Theme.STAGE_MUTED, x, 132);
            text(g2, ExperimentText.metric(values[i]),
                    Theme.sans(Font.BOLD, 24), Theme.PAPER, x, 160);
        }

        if (metrics.hasConfusionMatrix()) {
            drawMatrix(g2, metrics.getLabels(), metrics.getConfusionMatrix(), 188);
        }
    }

    /** Draws the matrix as cells. Without counts it draws empty cells. */
    private void drawMatrix(Graphics2D g2, String[] labels, int[][] counts, int top) {
        Font labelFont = Theme.sans(Font.PLAIN, 13);
        FontMetrics labelMetrics = g2.getFontMetrics(labelFont);
        int classes = labels.length;
        int left = PAD;
        int cellsTop = top;

        if (counts != null) {
            int widest = labelMetrics.stringWidth("Actual");
            for (String label : labels) {
                widest = Math.max(widest, labelMetrics.stringWidth(label));
            }
            left = PAD + widest + 18;
            cellsTop = top + 44;
            Font captionFont = Theme.sans(Font.BOLD, 13);
            text(g2, "Actual", captionFont, Theme.BRASS, PAD, top + 34);
            text(g2, "Predicted", captionFont, Theme.BRASS, left, top + 12);
        }

        int cellWidth = (getWidth() - PAD - left - GAP * (classes - 1)) / classes;
        int cellHeight = Math.min(180,
                (getHeight() - PAD - cellsTop - GAP * (classes - 1)) / classes);

        for (int row = 0; row < classes; row++) {
            int y = cellsTop + row * (cellHeight + GAP);
            if (counts != null) {
                text(g2, labels[row], labelFont, Theme.PAPER, PAD, y + cellHeight / 2 + 5);
                text(g2, labels[row], labelFont, Theme.PAPER,
                        left + row * (cellWidth + GAP), top + 34);
            }
            for (int column = 0; column < classes; column++) {
                int x = left + column * (cellWidth + GAP);
                int count = counts == null ? 0 : counts[row][column];
                Color fill = Theme.STAGE_DARK;
                Color textColor = Theme.STAGE_MUTED;
                if (count > 0) {
                    fill = row == column ? Theme.PAPER : Theme.ORANGE;
                    textColor = row == column ? Theme.INK : Color.WHITE;
                }
                Theme.fill(g2, fill, x, y, cellWidth, cellHeight, 11);
                if (counts != null) {
                    Font font = Theme.sans(Font.BOLD, count > 0 ? 26 : 18);
                    FontMetrics metrics = g2.getFontMetrics(font);
                    String number = String.valueOf(count);
                    text(g2, number, font, textColor,
                            x + (cellWidth - metrics.stringWidth(number)) / 2,
                            y + (cellHeight - metrics.getHeight()) / 2 + metrics.getAscent());
                }
            }
        }
    }

    private static void text(Graphics2D g2, String text, Font font, Color color, int x, int y) {
        g2.setFont(font);
        g2.setColor(color);
        g2.drawString(text, x, y);
    }
}
