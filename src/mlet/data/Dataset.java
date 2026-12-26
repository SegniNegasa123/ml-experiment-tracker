package mlet.data;

/**
 * Stores a named dataset containing numeric features and class labels.
 */
public class Dataset {

    private final String name;
    private final double[][] features;
    private final String[] labels;

    /**
     * Creates a named dataset.
     */
    public Dataset(String name, double[][] features, String[] labels) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Dataset name must not be empty.");
        }

        if (features == null || labels == null) {
            throw new IllegalArgumentException(
                    "Features and labels must not be null.");
        }

        if (features.length != labels.length) {
            throw new IllegalArgumentException(
                    "Each sample must have exactly one label.");
        }

        this.name = name;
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
     * Preserves compatibility with the original constructor.
     */
    public Dataset(double[][] features, String[] labels) {
        this("Unnamed Dataset", features, labels);
    }

    public String getName() {
        return name;
    }

    public double[][] getFeatures() {
        double[][] copy = new double[features.length][];

        for (int i = 0; i < features.length; i++) {
            copy[i] = features[i].clone();
        }

        return copy;
    }

    public String[] getLabels() {
        return labels.clone();
    }

    public int size() {
        return labels.length;
    }
}