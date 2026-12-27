package mlet.tracker;

/**
 * Calculates classification performance metrics.
 */
public class Metrics {

    private final double accuracy;

    /**
     * Creates a Metrics object.
     *
     * @param accuracy the calculated accuracy
     */
    private Metrics(double accuracy) {
        this.accuracy = accuracy;
    }

    /**
     * Restores a previously calculated accuracy value.
     */
    public static Metrics fromAccuracy(double accuracy) {
        if (!Double.isFinite(accuracy) || accuracy < 0.0 || accuracy > 1.0) {
            throw new IllegalArgumentException("Invalid accuracy value.");
        }

        return new Metrics(accuracy);
    }

    /**
     * Evaluates actual and predicted labels.
     */
    public static Metrics evaluate(String[] actual, String[] predicted) {

        if (actual == null || predicted == null) {
            throw new IllegalArgumentException("Arrays cannot be null.");
        }

        if (actual.length != predicted.length) {
            throw new IllegalArgumentException(
                    "Arrays must have equal lengths.");
        }

        int correct = 0;

        for (int i = 0; i < actual.length; i++) {

            if (actual[i] == null || predicted[i] == null) {
                throw new IllegalArgumentException(
                        "Labels cannot be null.");
            }

            if (actual[i].equals(predicted[i])) {
                correct++;
            }
        }

        double accuracy = 0.0;

        if (actual.length > 0) {
            accuracy = (double) correct / actual.length;
        }

        return new Metrics(accuracy);
    }

    /**
     * Returns the accuracy.
     */
    public double getAccuracy() {
        return accuracy;
    }

    @Override
    public String toString() {
        return "Accuracy: " + accuracy;
    }
}