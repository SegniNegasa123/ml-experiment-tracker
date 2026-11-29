
package mlet.data;

/**
 * Stores numeric feature values and one class label for each sample.
 */
public class Dataset {

    private final double[][] features;
    private final String[] labels;

    /**
     * Creates a dataset using feature rows and class labels.
     *
     * @param features numeric values for each sample
     * @param labels class label for each sample
     * @throws IllegalArgumentException if inputs are null or their sizes differ
     */
    public Dataset(double[][] features, String[] labels) {

        if (features == null || labels == null) {
            throw new IllegalArgumentException(
                    "Features and labels must not be null.");
        }

        if (features.length != labels.length) {
            throw new IllegalArgumentException(
                    "Each sample must have exactly one label.");
        }

        this.features = new double[features.length][];

        for (int i = 0; i < features.length; i++) {
            if (features[i] == null) {
                throw new IllegalArgumentException(
                        "Feature rows must not be null.");
            }

            this.features[i] = features[i].clone();
        }

        this.labels = labels.clone();
    }

    /**
     * Returns a copy of the feature rows.
     *
     * @return the feature values
     */
    public double[][] getFeatures() {

        double[][] copy = new double[features.length][];

        for (int i = 0; i < features.length; i++) {
            copy[i] = features[i].clone();
        }

        return copy;
    }

    /**
     * Returns a copy of the class labels.
     *
     * @return the class labels
     */
    public String[] getLabels() {
        return labels.clone();
    }

    /**
     * Returns the number of samples in the dataset.
     *
     * @return the number of samples
     */
    public int size() {
        return labels.length;
    }
}
