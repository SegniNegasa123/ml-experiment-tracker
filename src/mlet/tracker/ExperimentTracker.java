package mlet.tracker;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import mlet.data.Dataset;
import mlet.exception.ExperimentNotFoundException;
import mlet.model.Model;
import mlet.storage.ExperimentStorage;

/**
 * Manages machine learning experiments.
 */
public class ExperimentTracker {

    private final List<Experiment> experiments;
    private final ExperimentStorage storage;
    private int nextId;

    /**
     * Creates a tracker and loads previously saved experiments.
     *
     * @param storage storage implementation
     * @throws IOException if saved experiments cannot be loaded
     */
    public ExperimentTracker(ExperimentStorage storage) throws IOException {

        if (storage == null) {
            throw new IllegalArgumentException(
                    "Storage must not be null.");
        }

        this.storage = storage;
        this.experiments = new ArrayList<>();

        List<Experiment> savedExperiments = storage.load();

        if (savedExperiments != null) {
            this.experiments.addAll(savedExperiments);
        }

        this.nextId = 1;

        for (Experiment experiment : experiments) {
            if (experiment.getId() >= nextId) {
                nextId = experiment.getId() + 1;
            }
        }
    }

    /**
     * Runs a machine learning experiment.
     *
     * @param dataset dataset to use
     * @param model model to train
     * @param splitRatio proportion of samples used for training
     * @param seed random seed for reproducible splitting
     * @param notes experiment notes
     * @return completed experiment
     * @throws IOException if saving the experiment fails
     */
    public Experiment runExperiment(
            Dataset dataset,
            Model model,
            double splitRatio,
            long seed,
            String notes) throws IOException {

        if (dataset == null || model == null) {
            throw new IllegalArgumentException(
                    "Dataset and model must not be null.");
        }

        if (!Double.isFinite(splitRatio)
                || splitRatio <= 0.0
                || splitRatio >= 1.0) {
            throw new IllegalArgumentException(
                    "Split ratio must be between 0 and 1.");
        }

        if (dataset.size() < 2) {
            throw new IllegalArgumentException(
                    "Dataset must contain at least two samples.");
        }

        // Get dataset contents.
        double[][] features = dataset.getFeatures();
        String[] labels = dataset.getLabels();

        // Create and shuffle sample indices.
        List<Integer> indices = new ArrayList<>();

        for (int i = 0; i < dataset.size(); i++) {
            indices.add(i);
        }

        Collections.shuffle(indices, new Random(seed));

        // Determine training and testing sizes.
        int trainSize = (int) Math.round(
                dataset.size() * splitRatio);

        trainSize = Math.max(
                1, Math.min(trainSize, dataset.size() - 1));

        int testSize = dataset.size() - trainSize;

        // Create training data.
        double[][] trainFeatures = new double[trainSize][];
        String[] trainLabels = new String[trainSize];

        for (int i = 0; i < trainSize; i++) {
            int index = indices.get(i);

            trainFeatures[i] = features[index];
            trainLabels[i] = labels[index];
        }

        Dataset trainData = new Dataset(
                dataset.getName(),
                trainFeatures,
                trainLabels);

        // Train the model and measure training time.
        long startTime = System.nanoTime();

        model.train(trainData);

        long endTime = System.nanoTime();

        long trainingTimeMillis =
                (endTime - startTime) / 1_000_000;

        // Predict test samples.
        String[] actual = new String[testSize];
        String[] predicted = new String[testSize];

        for (int i = 0; i < testSize; i++) {

            int index = indices.get(trainSize + i);

            actual[i] = labels[index];
            predicted[i] = model.predict(features[index]);
        }

        // Calculate performance metrics.
        Metrics metrics = Metrics.evaluate(actual, predicted);

        // Create experiment record.
        Experiment experiment = new Experiment(
                nextId,
                Instant.now(),
                dataset.getName(),
                model.getName(),
                model.getParameters(),
                splitRatio,
                seed,
                metrics,
                trainingTimeMillis,
                notes == null ? "" : notes);

        // Save the experiment.
        experiments.add(experiment);

        try {
            storage.save(getAll());
        } catch (IOException e) {
            experiments.remove(experiment);
            throw e;
        }

        nextId++;

        return experiment;
    }

    /**
     * Returns all experiments.
     */
    public List<Experiment> getAll() {
        return Collections.unmodifiableList(
                new ArrayList<>(experiments));
    }

    /**
     * Finds an experiment by its ID.
     */
    public Optional<Experiment> findById(int id) {

        return experiments.stream()
                .filter(experiment -> experiment.getId() == id)
                .findFirst();
    }

    /**
     * Returns the experiment with the given ID.
     *
     * @param id experiment ID
     * @return the matching experiment
     * @throws ExperimentNotFoundException if no experiment has this ID
     */
    public Experiment getById(int id) throws ExperimentNotFoundException {

        Optional<Experiment> experiment = findById(id);

        if (experiment.isEmpty()) {
            throw new ExperimentNotFoundException(
                    "Experiment #" + id + " was not found.");
        }

        return experiment.get();
    }

    /**
     * Searches experiments by model name.
     */
    public List<Experiment> searchByModel(String modelName) {

        if (modelName == null) {
            throw new IllegalArgumentException(
                    "Model name must not be null.");
        }

        List<Experiment> results = new ArrayList<>();

        for (Experiment experiment : experiments) {

            if (experiment.getModelName()
                    .equalsIgnoreCase(modelName)) {
                results.add(experiment);
            }
        }

        return results;
    }

    /**
     * Searches experiments by dataset name.
     */
    public List<Experiment> searchByDataset(String datasetName) {

        if (datasetName == null) {
            throw new IllegalArgumentException(
                    "Dataset name must not be null.");
        }

        List<Experiment> results = new ArrayList<>();

        for (Experiment experiment : experiments) {

            if (experiment.getDatasetName()
                    .equalsIgnoreCase(datasetName)) {
                results.add(experiment);
            }
        }

        return results;
    }

    /**
     * Sorts experiments by a selected metric.
     *
     * Supported metrics:
     * accuracy
     * trainingTime
     * timestamp
     * id
     */
    public List<Experiment> sortBy(String metric) {

        if (metric == null) {
            throw new IllegalArgumentException(
                    "Metric must not be null.");
        }

        List<Experiment> sorted = new ArrayList<>(experiments);

        switch (metric.toLowerCase()) {

            case "accuracy":
                sorted.sort(
                        Comparator.comparingDouble(
                                (Experiment e) ->
                                        e.getMetrics().getAccuracy())
                                .reversed());
                break;

            case "trainingtime":
            case "trainingtimemillis":
                sorted.sort(
                        Comparator.comparingLong(
                                Experiment::getTrainingTimeMillis));
                break;

            case "timestamp":
                sorted.sort(
                        Comparator.comparing(
                                Experiment::getTimestamp).reversed());
                break;

            case "id":
                sorted.sort(
                        Comparator.comparingInt(
                                Experiment::getId));
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported sorting metric: " + metric);
        }

        return sorted;
    }
}
