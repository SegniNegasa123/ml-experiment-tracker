package mlet.data;

/**
 * A table of numeric feature rows with one class label per row.
 * The arrays should be treated as read-only after construction.
 */
public class Dataset {
    private final double[][] features;
    private final String[] labels;

    /**
     * Creates a dataset.
     *
     * @param features one row of numeric values per sample
     * @param labels   the class label of each sample
     * @throws IllegalArgumentException if an input is null or the sizes differ
     */
    public Dataset(double[][] features, String[] labels) {
        if (features == null || labels == null) {
            throw new IllegalArgumentException("Features and labels must not be null.");
        }
        if (features.length != labels.length) {
            throw new IllegalArgumentException("Each sample needs exactly one label.");
        }
        this.features = features;
        this.labels = labels;
    }

    /** @return the feature rows */
    public double[][] getFeatures() {
        return features;
    }

    /** @return the class labels */
    public String[] getLabels() {
        return labels;
    }

    /** @return the number of samples */
    public int size() {
        return labels.length;
    }
}