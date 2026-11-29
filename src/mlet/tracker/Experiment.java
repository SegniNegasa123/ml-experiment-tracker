package mlet.tracker;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * Stores the configuration and results of one machine learning experiment.
 */
public class Experiment implements Comparable<Experiment> {
    private final int id;
    private final Instant timestamp;
    private final String datasetName;
    private final String modelName;
    private final Map<String, String> parameters;
    private final double splitRatio;
    private final long seed;
    private final Metrics metrics;
    private final long trainingTimeMillis;
    private final String notes;

    /**
     * Creates an experiment record.
     *
     * @param id               unique experiment identifier
     * @param timestamp        time the experiment was recorded
     * @param datasetName      name of the dataset
     * @param modelName        name of the model
     * @param parameters       model parameters
     * @param splitRatio       fraction of data used for training, between 0 and 1
     * @param seed             random seed used by the experiment
     * @param metrics          evaluation metrics
     * @param trainingTimeMillis training duration in milliseconds
     * @param notes            additional notes
     */
    public Experiment(
            int id,
            Instant timestamp,
            String datasetName,
            String modelName,
            Map<String, String> parameters,
            double splitRatio,
            long seed,
            Metrics metrics,
            long trainingTimeMillis,
            String notes) {
        this.id = id;
        this.timestamp = Objects.requireNonNull(timestamp, "Timestamp must not be null.");
        this.datasetName = Objects.requireNonNull(datasetName, "Dataset name must not be null.");
        this.modelName = Objects.requireNonNull(modelName, "Model name must not be null.");
        this.parameters = Map.copyOf(
                Objects.requireNonNull(parameters, "Parameters must not be null."));
        if (!Double.isFinite(splitRatio) || splitRatio <= 0.0 || splitRatio >= 1.0) {
            throw new IllegalArgumentException("Split ratio must be between 0 and 1.");
        }
        if (trainingTimeMillis < 0) {
            throw new IllegalArgumentException("Training time must not be negative.");
        }
        this.splitRatio = splitRatio;
        this.seed = seed;
        this.metrics = Objects.requireNonNull(metrics, "Metrics must not be null.");
        this.trainingTimeMillis = trainingTimeMillis;
        this.notes = Objects.requireNonNull(notes, "Notes must not be null.");
    }

    /** @return the experiment identifier */
    public int getId() {
        return id;
    }

    /** @return the time the experiment was recorded */
    public Instant getTimestamp() {
        return timestamp;
    }

    /** @return the dataset name */
    public String getDatasetName() {
        return datasetName;
    }

    /** @return the model name */
    public String getModelName() {
        return modelName;
    }

    /** @return the model parameters */
    public Map<String, String> getParameters() {
        return parameters;
    }

    /** @return the fraction of data used for training */
    public double getSplitRatio() {
        return splitRatio;
    }

    /** @return the random seed */
    public long getSeed() {
        return seed;
    }

    /** @return the evaluation metrics */
    public Metrics getMetrics() {
        return metrics;
    }

    /** @return the training duration in milliseconds */
    public long getTrainingTimeMillis() {
        return trainingTimeMillis;
    }

    /** @return additional notes */
    public String getNotes() {
        return notes;
    }

    /**
     * Compares experiments chronologically, using the identifier to break timestamp ties.
     *
     * @param other experiment to compare with
     * @return comparison result
     */
    @Override
    public int compareTo(Experiment other) {
        Objects.requireNonNull(other, "Experiment to compare must not be null.");
        int timestampComparison = timestamp.compareTo(other.timestamp);
        return timestampComparison != 0 ? timestampComparison : Integer.compare(id, other.id);
    }

    /** @return a readable representation of this experiment */
    @Override
    public String toString() {
        return "Experiment{"
                + "id=" + id
                + ", timestamp=" + timestamp
                + ", datasetName='" + datasetName + '\''
                + ", modelName='" + modelName + '\''
                + ", parameters=" + parameters
                + ", splitRatio=" + splitRatio
                + ", seed=" + seed
                + ", metrics=" + metrics
                + ", trainingTimeMillis=" + trainingTimeMillis
                + ", notes='" + notes + '\''
                + '}';
    }
}
