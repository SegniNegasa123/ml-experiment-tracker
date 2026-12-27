package mlet.data;

import java.util.Arrays;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

/**
 * Stores numeric feature values and one class label for each sample.
 */
public class Dataset {

    /**
     * Holds the training and test subsets produced by {@link #split(double, long)}.
     */
    public static final class Split {
        private final Dataset train;
        private final Dataset test;

        /**
         * Creates a train/test split holder.
         *
         * @param train training subset
         * @param test  test subset
         */
        public Split(Dataset train, Dataset test) {
            if (train == null || test == null) {
                throw new IllegalArgumentException("Train and test datasets must not be null.");
            }
            this.train = train;
            this.test = test;
        }

        /**
         * Returns the training subset.
         *
         * @return training dataset
         */
        public Dataset getTrain() {
            return train;
        }

        /**
         * Returns the test subset.
         *
         * @return test dataset
         */
        public Dataset getTest() {
            return test;
        }
    }

    private final String name;
    private final double[][] features;
    private final String[] labels;
    private final int featureCount;

    /**
     * Creates an unnamed dataset using defensive copies of feature rows and class labels.
     *
     * @param features numeric values for each sample
     * @param labels   class label for each sample
     * @throws IllegalArgumentException if inputs are null, inconsistent, or contain invalid values
     */
    public Dataset(double[][] features, String[] labels) {
        this("unnamed", features, labels);
    }

    /**
     * Creates a named dataset using defensive copies of feature rows and class labels.
     *
     * @param name     display name of the dataset
     * @param features numeric values for each sample
     * @param labels   class label for each sample
     * @throws IllegalArgumentException if inputs are null, inconsistent, or contain invalid values
     */
    public Dataset(String name, double[][] features, String[] labels) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Dataset name must not be null or blank.");
        }
        if (features == null || labels == null) {
            throw new IllegalArgumentException("Features and labels must not be null.");
        }
        if (features.length != labels.length) {
            throw new IllegalArgumentException("Each sample must have exactly one label.");
        }

        int expectedColumns = -1;
        double[][] copiedFeatures = new double[features.length][];
        String[] copiedLabels = new String[labels.length];

        for (int i = 0; i < features.length; i++) {
            if (features[i] == null) {
                throw new IllegalArgumentException("Feature rows must not be null.");
            }
            if (expectedColumns == -1) {
                expectedColumns = features[i].length;
            } else if (features[i].length != expectedColumns) {
                throw new IllegalArgumentException(
                        "All feature rows must have the same number of columns.");
            }
            for (int j = 0; j < features[i].length; j++) {
                if (!Double.isFinite(features[i][j])) {
                    throw new IllegalArgumentException(
                            "Feature values must be finite numbers.");
                }
            }
            if (labels[i] == null || labels[i].isBlank()) {
                throw new IllegalArgumentException("Class labels must not be null or blank.");
            }
            copiedFeatures[i] = features[i].clone();
            copiedLabels[i] = labels[i];
        }

        this.name = name;
        this.features = copiedFeatures;
        this.labels = copiedLabels;
        this.featureCount = expectedColumns == -1 ? 0 : expectedColumns;
    }

    /**
     * Returns the dataset name.
     *
     * @return the dataset name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns a defensive copy of the feature rows.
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
     * Returns a defensive copy of the class labels.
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

    /**
     * Returns the number of numeric features per sample.
     *
     * @return the feature count, or 0 if the dataset is empty
     */
    public int getFeatureCount() {
        return featureCount;
    }

    /**
     * Returns the distinct class labels in sorted alphabetical order.
     *
     * @return a new array of distinct class names
     */
    public String[] getClassNames() {
        Set<String> classes = new TreeSet<>();
        for (String label : labels) {
            classes.add(label);
        }
        return classes.toArray(new String[0]);
    }

    /**
     * Splits this dataset into reproducible shuffled training and test subsets.
     *
     * @param trainFraction fraction of samples assigned to training, strictly between 0 and 1
     * @param seed          random seed for reproducible shuffling
     * @return a {@link Split} containing the training and test datasets
     * @throws IllegalArgumentException if the fraction is out of range or size is less than 2
     */
    public Split split(double trainFraction, long seed) {
        if (!Double.isFinite(trainFraction) || trainFraction <= 0.0 || trainFraction >= 1.0) {
            throw new IllegalArgumentException(
                    "Train fraction must be strictly between 0 and 1.");
        }
        int total = size();
        if (total < 2) {
            throw new IllegalArgumentException(
                    "Dataset must contain at least 2 samples to split.");
        }

        int[] indices = new int[total];
        for (int i = 0; i < total; i++) {
            indices[i] = i;
        }

        Random random = new Random(seed);
        for (int i = total - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int temp = indices[i];
            indices[i] = indices[j];
            indices[j] = temp;
        }

        int trainSize = (int) Math.round(total * trainFraction);
        trainSize = Math.max(1, Math.min(total - 1, trainSize));
        int testSize = total - trainSize;

        double[][] trainFeatures = new double[trainSize][];
        String[] trainLabels = new String[trainSize];
        for (int i = 0; i < trainSize; i++) {
            int idx = indices[i];
            trainFeatures[i] = features[idx].clone();
            trainLabels[i] = labels[idx];
        }

        double[][] testFeatures = new double[testSize][];
        String[] testLabels = new String[testSize];
        for (int i = 0; i < testSize; i++) {
            int idx = indices[trainSize + i];
            testFeatures[i] = features[idx].clone();
            testLabels[i] = labels[idx];
        }

        return new Split(
                new Dataset(name, trainFeatures, trainLabels),
                new Dataset(name, testFeatures, testLabels));
    }

    /**
     * Returns a new dataset whose features are min-max normalized to the range {@code [0, 1]}.
     * Constant features (where min equals max) are scaled to {@code 0.0}.
     *
     * @return a normalized copy of this dataset
     */
    public Dataset normalize() {
        int total = size();
        if (total == 0 || featureCount == 0) {
            return new Dataset(name, features, labels);
        }

        double[] min = new double[featureCount];
        double[] max = new double[featureCount];
        Arrays.fill(min, Double.POSITIVE_INFINITY);
        Arrays.fill(max, Double.NEGATIVE_INFINITY);

        for (double[] row : features) {
            for (int j = 0; j < featureCount; j++) {
                if (row[j] < min[j]) {
                    min[j] = row[j];
                }
                if (row[j] > max[j]) {
                    max[j] = row[j];
                }
            }
        }

        double[][] normalized = new double[total][featureCount];
        for (int i = 0; i < total; i++) {
            for (int j = 0; j < featureCount; j++) {
                double range = max[j] - min[j];
                normalized[i][j] = range == 0.0 ? 0.0 : (features[i][j] - min[j]) / range;
            }
        }

        return new Dataset(name, normalized, labels);
    }

    /**
     * Returns a concise summary of this dataset.
     *
     * @return formatted dataset description
     */
    @Override
    public String toString() {
        return "Dataset{name='" + name + '\''
                + ", samples=" + size()
                + ", features=" + featureCount
                + ", classes=" + Arrays.toString(getClassNames())
                + '}';
    }
}
