package mlet.tracker;

import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;

/**
 * Classification metrics calculated from a confusion matrix.
 *
 * <p>Precision, recall and F1-score are macro averages: each one is calculated
 * per class first, and then averaged so that every class counts equally.
 */
public class Metrics {

    private final String[] labels;
    private final int[][] confusionMatrix;
    private final double accuracy;
    private final double precision;
    private final double recall;
    private final double f1;

    /** Used by {@link #fromAccuracy(double)} when only the accuracy is known. */
    private Metrics(double accuracy) {
        this.labels = new String[0];
        this.confusionMatrix = new int[0][0];
        this.accuracy = accuracy;
        this.precision = Double.NaN;
        this.recall = Double.NaN;
        this.f1 = Double.NaN;
    }

    /** Calculates every metric from the confusion matrix. */
    private Metrics(String[] labels, int[][] matrix) {
        this.labels = labels;
        this.confusionMatrix = matrix;

        int classes = labels.length;
        int total = 0;
        int correct = 0;
        double precisionSum = 0.0;
        double recallSum = 0.0;
        double f1Sum = 0.0;

        for (int c = 0; c < classes; c++) {
            int truePositives = matrix[c][c];
            int actualCount = 0;
            int predictedCount = 0;

            for (int other = 0; other < classes; other++) {
                actualCount += matrix[c][other];
                predictedCount += matrix[other][c];
            }

            double classPrecision = divide(truePositives, predictedCount);
            double classRecall = divide(truePositives, actualCount);

            precisionSum += classPrecision;
            recallSum += classRecall;
            f1Sum += divide(2 * classPrecision * classRecall,
                    classPrecision + classRecall);

            total += actualCount;
            correct += truePositives;
        }

        this.accuracy = divide(correct, total);
        this.precision = divide(precisionSum, classes);
        this.recall = divide(recallSum, classes);
        this.f1 = divide(f1Sum, classes);
    }

    /**
     * Compares the actual labels with the predicted labels.
     *
     * @param actual    the correct labels
     * @param predicted the labels predicted by the model
     * @return the calculated metrics
     * @throws IllegalArgumentException if the arrays are null, contain null, or differ in length
     */
    public static Metrics evaluate(String[] actual, String[] predicted) {
        if (actual == null || predicted == null) {
            throw new IllegalArgumentException("Arrays cannot be null.");
        }
        if (actual.length != predicted.length) {
            throw new IllegalArgumentException("Arrays must have equal lengths.");
        }

        // TreeSet removes duplicates and keeps the class names sorted.
        Set<String> classNames = new TreeSet<>();
        for (int i = 0; i < actual.length; i++) {
            if (actual[i] == null || predicted[i] == null) {
                throw new IllegalArgumentException("Labels cannot be null.");
            }
            classNames.add(actual[i]);
            classNames.add(predicted[i]);
        }

        String[] labels = classNames.toArray(new String[0]);
        int[][] matrix = new int[labels.length][labels.length];
        for (int i = 0; i < actual.length; i++) {
            int row = Arrays.binarySearch(labels, actual[i]);
            int column = Arrays.binarySearch(labels, predicted[i]);
            matrix[row][column]++;
        }

        return new Metrics(labels, matrix);
    }

    /**
     * Rebuilds the metrics from a saved confusion matrix.
     *
     * @param labels class names, in the same order as the rows and columns
     * @param matrix counts, where rows are actual classes and columns are predicted classes
     * @return the calculated metrics
     * @throws IllegalArgumentException if the matrix does not match the labels
     */
    public static Metrics fromConfusionMatrix(String[] labels, int[][] matrix) {
        if (labels == null || matrix == null || labels.length == 0
                || labels.length != matrix.length) {
            throw new IllegalArgumentException("Confusion matrix does not match the labels.");
        }
        for (int[] row : matrix) {
            if (row == null || row.length != labels.length) {
                throw new IllegalArgumentException("Confusion matrix must be square.");
            }
            for (int count : row) {
                if (count < 0) {
                    throw new IllegalArgumentException("Counts must not be negative.");
                }
            }
        }
        return new Metrics(labels.clone(), copy(matrix));
    }

    /**
     * Restores an old record that only has an accuracy value.
     *
     * @param accuracy the saved accuracy, between 0 and 1
     * @return metrics without precision, recall, F1-score or confusion matrix
     * @throws IllegalArgumentException if the accuracy is out of range
     */
    public static Metrics fromAccuracy(double accuracy) {
        if (!Double.isFinite(accuracy) || accuracy < 0.0 || accuracy > 1.0) {
            throw new IllegalArgumentException("Invalid accuracy value.");
        }
        return new Metrics(accuracy);
    }

    /** @return true if the confusion matrix is available, false for old accuracy-only records */
    public boolean hasConfusionMatrix() {
        return labels.length > 0;
    }

    /** @return the fraction of correct predictions */
    public double getAccuracy() {
        return accuracy;
    }

    /** @return the number of correct predictions, or 0 if there is no confusion matrix */
    public int getCorrectCount() {
        int correct = 0;
        for (int i = 0; i < confusionMatrix.length; i++) {
            correct += confusionMatrix[i][i];
        }
        return correct;
    }

    /** @return the number of tested samples, or 0 if there is no confusion matrix */
    public int getTotalCount() {
        int total = 0;
        for (int[] row : confusionMatrix) {
            for (int count : row) {
                total += count;
            }
        }
        return total;
    }

    /** @return the macro precision, or NaN if it is not available */
    public double getPrecision() {
        return precision;
    }

    /** @return the macro recall, or NaN if it is not available */
    public double getRecall() {
        return recall;
    }

    /** @return the macro F1-score, or NaN if it is not available */
    public double getF1() {
        return f1;
    }

    /** @return a copy of the class names, in the order used by the confusion matrix */
    public String[] getLabels() {
        return labels.clone();
    }

    /** @return a copy of the counts; rows are actual classes, columns are predicted classes */
    public int[][] getConfusionMatrix() {
        return copy(confusionMatrix);
    }

    /** @return the confusion matrix as a text table that is ready to print */
    public String formatConfusionMatrix() {
        if (!hasConfusionMatrix()) {
            return "Confusion matrix is not available.";
        }

        int width = 6;
        for (String label : labels) {
            width = Math.max(width, label.length());
        }
        String cell = "  %" + width + "s";

        StringBuilder table = new StringBuilder();
        table.append("Confusion matrix (rows = actual, columns = predicted)");
        table.append(System.lineSeparator()).append(String.format(cell, ""));
        for (String label : labels) {
            table.append(String.format(cell, label));
        }
        for (int row = 0; row < labels.length; row++) {
            table.append(System.lineSeparator()).append(String.format(cell, labels[row]));
            for (int count : confusionMatrix[row]) {
                table.append(String.format(cell, count));
            }
        }
        return table.toString();
    }

    @Override
    public String toString() {
        return "Metrics{accuracy=" + accuracy
                + ", precision=" + precision
                + ", recall=" + recall
                + ", f1=" + f1 + '}';
    }

    /** Divides two numbers and returns 0 when the denominator is 0. */
    private static double divide(double numerator, double denominator) {
        return denominator == 0 ? 0.0 : numerator / denominator;
    }

    private static int[][] copy(int[][] matrix) {
        int[][] result = new int[matrix.length][];
        for (int i = 0; i < matrix.length; i++) {
            result[i] = matrix[i].clone();
        }
        return result;
    }
}
