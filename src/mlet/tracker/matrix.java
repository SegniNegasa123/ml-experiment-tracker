package mlet.tracker;

/**
 * Calculates classification performance metrics.
 */
public class Metrics {

    private double accuracy;

    /**
     * Creates a Metrics object.
     *
     * @param accuracy the calculated accuracy
     */
    private Metrics(double accuracy) {
        this.accuracy = accuracy;
    }

    /**
     * Evaluates actual and predicted labels.
     *
     * @param actual the correct class labels
     * @param predicted the predicted class labels
     * @return a Metrics object containing the accuracy
     */
    public static Metrics evaluate(
            String[] actual, String[] predicted) {

        if (actual == null || predicted == null) {
            throw new IllegalArgumentException(
                    "Arrays cannot be null.");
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
     * Returns the classification accuracy.
     *
     * @return accuracy between 0.0 and 1.0
     */
    public double getAccuracy() {
        return accuracy;
    }
}
