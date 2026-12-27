package mlet;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

import mlet.data.CsvLoader;
import mlet.data.Dataset;
import mlet.exception.DatasetException;
import mlet.exception.ExperimentNotFoundException;
import mlet.exception.InvalidSettingException;
import mlet.model.KNNModel;
import mlet.model.Model;
import mlet.model.NaiveBayesModel;
import mlet.storage.CsvExporter;
import mlet.storage.ExperimentStorage;
import mlet.storage.FileExperimentStorage;
import mlet.tracker.Experiment;
import mlet.tracker.ExperimentText;
import mlet.tracker.ExperimentTracker;
import mlet.tracker.Metrics;

/**
 * Entry point of the ML Experiment Tracker application.
 */
public class Main {

    private static final String EXPERIMENTS_FILE = "data/experiments.txt";
    private static final double MIN_SPLIT = 0.1;
    private static final double MAX_SPLIT = 0.9;

    private static final Scanner INPUT = new Scanner(System.in);

    private static ExperimentTracker tracker;

    /**
     * Loads the saved experiments and starts the menu.
     *
     * @param args not used
     */
    public static void main(String[] args) {

        // Always print decimals with a dot, whatever the computer's language is.
        Locale.setDefault(Locale.ROOT);

        System.out.println("=== ML Experiment Tracker (MLET) ===");

        try {
            ExperimentStorage storage =
                    new FileExperimentStorage(EXPERIMENTS_FILE);

            tracker = new ExperimentTracker(storage);

            System.out.println("Saved experiments loaded: " + tracker.getAll().size());

            runMenu();

        } catch (IOException e) {
            System.out.println("Could not read the saved experiments: " + e.getMessage());
            System.out.println("Fix or delete " + EXPERIMENTS_FILE + ", then start again.");
        } catch (IllegalStateException e) {
            System.out.println();
            System.out.println(e.getMessage());
        }

        System.out.println("Goodbye!");
    }

    /**
     * Displays the main menu.
     */
    private static void runMenu() {

        boolean running = true;

        while (running) {

            printMenu();

            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {

                    case 1:
                        runExperiment();
                        break;

                    case 2:
                        listExperiments();
                        break;

                    case 3:
                        compareExperiments();
                        break;

                    case 4:
                        searchExperiments();
                        break;

                    case 5:
                        sortExperiments();
                        break;

                    case 6:
                        exportCSV();
                        break;

                    case 0:
                        running = false;
                        break;

                    default:
                        System.out.println("Invalid option.");
                }

            } catch (IOException | IllegalArgumentException | DatasetException
                    | ExperimentNotFoundException | InvalidSettingException e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    /**
     * Prints available menu options.
     */
    private static void printMenu() {

        System.out.println();
        System.out.println("========== MAIN MENU ==========");
        System.out.println("1. Run experiment");
        System.out.println("2. List experiments");
        System.out.println("3. Compare experiments");
        System.out.println("4. Search experiments");
        System.out.println("5. Sort experiments");
        System.out.println("6. Export experiments to CSV");
        System.out.println("0. Exit");
        System.out.println("===============================");
    }

    /**
     * Runs a new experiment.
     */
    private static void runExperiment()
            throws IOException, DatasetException, InvalidSettingException {

        System.out.println("\n--- Run Experiment ---");

        Dataset dataset = chooseDataset();

        Model model = chooseModel();

        double splitRatio = readDouble(
                "Enter training split ratio (0.1 - 0.9): ");

        // Written with "!" so that NaN (not a number) is rejected too.
        while (!(splitRatio >= MIN_SPLIT && splitRatio <= MAX_SPLIT)) {
            System.out.println("The ratio must be from 0.1 to 0.9.");
            splitRatio = readDouble("Enter training split ratio (0.1 - 0.9): ");
        }

        long seed = readLong("Enter random seed: ");

        String notes = readLine("Enter experiment notes (optional): ");

        System.out.println("\nRunning experiment...");

        Experiment experiment = tracker.runExperiment(
                dataset,
                model,
                splitRatio,
                seed,
                notes);

        System.out.println("\nExperiment completed successfully!");
        printExperiment(experiment);
        System.out.println();
        System.out.println(experiment.getMetrics().formatConfusionMatrix());
    }

    /**
     * Lets the user select a CSV dataset and prints its summary.
     */
    private static Dataset chooseDataset()
            throws DatasetException, InvalidSettingException {

        System.out.println("\nAvailable datasets:");
        System.out.println("1. Iris (data/iris.csv)");
        System.out.println("2. Wine (data/wine.csv)");

        int choice = readInt("Choose dataset: ");

        if (choice == 1) {
            return loadDatasetWithSummary("data/iris.csv");
        }
        if (choice == 2) {
            return loadDatasetWithSummary("data/wine.csv");
        }

        throw new InvalidSettingException(
                "Invalid dataset selection.");
    }

    /**
     * Loads a dataset from CSV and prints sample count, feature count, and class distribution.
     */
    private static Dataset loadDatasetWithSummary(String path) throws DatasetException {
        Dataset dataset = CsvLoader.load(path);
        System.out.println("\nLoaded dataset: " + dataset.getName() + " (" + path + ")");
        System.out.println("Samples: " + dataset.size());
        System.out.println("Features: " + dataset.getFeatureCount());

        Map<String, Integer> distribution = new TreeMap<>();
        for (String label : dataset.getLabels()) {
            distribution.merge(label, 1, Integer::sum);
        }
        System.out.println("Class distribution:");
        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            System.out.println("  " + entry.getKey() + ": " + entry.getValue());
        }
        return dataset;
    }

    /**
     * Lets the user select a machine learning model.
     */
    private static Model chooseModel() throws InvalidSettingException {

        System.out.println("\nAvailable models:");
        System.out.println("1. k-Nearest Neighbors");
        System.out.println("2. Gaussian Naive Bayes");

        int choice = readInt("Choose model: ");

        switch (choice) {

            case 1:
                int k = readInt("Enter k (number of neighbors): ");

                if (k < 1) {
                    throw new InvalidSettingException(
                            "k must be at least 1.");
                }

                return new KNNModel(k);

            case 2:
                return new NaiveBayesModel();

            default:
                throw new InvalidSettingException(
                        "Invalid model selection.");
        }
    }

    /**
     * Displays all recorded experiments.
     */
    private static void listExperiments() {

        System.out.println("\n--- All Experiments ---");

        List<Experiment> experiments = tracker.getAll();

        if (experiments.isEmpty()) {
            System.out.println("No experiments found.");
            return;
        }

        for (Experiment experiment : experiments) {
            printExperiment(experiment);
        }
    }

    /**
     * Prints one experiment as a short, readable block.
     */
    private static void printExperiment(Experiment experiment) {

        System.out.println();
        System.out.printf("Experiment #%d  (%s)%n",
                experiment.getId(), ExperimentText.dateTime(experiment));
        System.out.printf("  Dataset:       %s%n", experiment.getDatasetName());
        String parameters = ExperimentText.parameters(experiment);
        System.out.printf("  Model:         %s%s%n", experiment.getModelName(),
                parameters.isEmpty() ? "" : " (" + parameters + ")");
        System.out.printf("  Split / seed:  %s / %d%n",
                experiment.getSplitRatio(), experiment.getSeed());
        Metrics metrics = experiment.getMetrics();
        System.out.printf("  Accuracy:      %s%n", ExperimentText.metric(metrics.getAccuracy()));
        if (metrics.hasConfusionMatrix()) {
            System.out.printf("  Correct:       %d of %d%n",
                    metrics.getCorrectCount(), metrics.getTotalCount());
        }
        System.out.printf("  Precision:     %s%n", ExperimentText.metric(metrics.getPrecision()));
        System.out.printf("  Recall:        %s%n", ExperimentText.metric(metrics.getRecall()));
        System.out.printf("  F1-score:      %s%n", ExperimentText.metric(metrics.getF1()));
        System.out.printf("  Training time: %s%n", ExperimentText.trainingTime(experiment));

        if (!experiment.getNotes().isEmpty()) {
            System.out.printf("  Notes:         %s%n", experiment.getNotes());
        }
    }

    /**
     * Compares two experiments.
     */
    private static void compareExperiments()
            throws ExperimentNotFoundException, InvalidSettingException {

        System.out.println("\n--- Compare Experiments ---");

        if (tracker.getAll().size() < 2) {
            System.out.println(
                    "At least two experiments are required.");
            return;
        }

        int firstId = readInt("Enter first experiment ID: ");
        int secondId = readInt("Enter second experiment ID: ");

        if (firstId == secondId) {
            throw new InvalidSettingException("Choose two different experiments.");
        }

        displayComparison(tracker.getById(firstId), tracker.getById(secondId));
    }

    /**
     * Displays a comparison between two experiments.
     */
    private static void displayComparison(
            Experiment first, Experiment second) {

        System.out.println("\n========== COMPARISON ==========");

        System.out.printf("%-20s %-22s %-22s%n", "",
                "Experiment " + first.getId(),
                "Experiment " + second.getId());
        System.out.printf("%-20s %-22s %-22s%n", "Model",
                first.getModelName(), second.getModelName());
        String firstParameters = ExperimentText.parameters(first);
        String secondParameters = ExperimentText.parameters(second);
        System.out.printf("%-20s %-22s %-22s%n", "Parameters",
                firstParameters.isEmpty() ? "none" : firstParameters,
                secondParameters.isEmpty() ? "none" : secondParameters);
        System.out.printf("%-20s %-22s %-22s%n", "Dataset",
                first.getDatasetName(), second.getDatasetName());
        System.out.printf("%-20s %-22s %-22s%n", "Split ratio",
                first.getSplitRatio(), second.getSplitRatio());
        System.out.printf("%-20s %-22d %-22d%n", "Seed",
                first.getSeed(), second.getSeed());
        Metrics a = first.getMetrics();
        Metrics b = second.getMetrics();
        System.out.printf("%-20s %-22s %-22s%n", "Accuracy",
                ExperimentText.metric(a.getAccuracy()), ExperimentText.metric(b.getAccuracy()));
        System.out.printf("%-20s %-22s %-22s%n", "Precision (macro)",
                ExperimentText.metric(a.getPrecision()), ExperimentText.metric(b.getPrecision()));
        System.out.printf("%-20s %-22s %-22s%n", "Recall (macro)",
                ExperimentText.metric(a.getRecall()), ExperimentText.metric(b.getRecall()));
        System.out.printf("%-20s %-22s %-22s%n", "F1-score (macro)",
                ExperimentText.metric(a.getF1()), ExperimentText.metric(b.getF1()));
        System.out.printf("%-20s %-22s %-22s%n", "Training time",
                ExperimentText.trainingTime(first), ExperimentText.trainingTime(second));

        System.out.println();
        System.out.println(ExperimentText.better(first, second));
        System.out.println("================================");
    }

    /**
     * Searches experiments by model or dataset.
     */
    private static void searchExperiments() {

        System.out.println("\n--- Search Experiments ---");
        System.out.println("1. Search by model");
        System.out.println("2. Search by dataset");

        int choice = readInt("Choose search type: ");

        if (choice != 1 && choice != 2) {
            System.out.println("Invalid search option.");
            return;
        }

        List<Experiment> results;

        if (choice == 1) {
            results = tracker.searchByModel(
                    readLine("Enter model name (k-NN or Naive Bayes): "));
        } else {
            results = tracker.searchByDataset(
                    readLine("Enter dataset name (iris or wine): "));
        }

        if (results.isEmpty()) {
            System.out.println("No matching experiments found.");
            return;
        }

        for (Experiment experiment : results) {
            printExperiment(experiment);
        }
    }

    /**
     * Sorts experiments using a selected metric.
     */
    private static void sortExperiments() {

        System.out.println("\n--- Sort Experiments ---");

        if (tracker.getAll().isEmpty()) {
            System.out.println("No experiments found.");
            return;
        }

        System.out.println("1. Accuracy (highest first)");
        System.out.println("2. Training time (fastest first)");
        System.out.println("3. Date (newest first)");
        System.out.println("4. ID");

        int choice = readInt("Choose sorting method: ");

        String metric;

        switch (choice) {

            case 1:
                metric = "accuracy";
                break;

            case 2:
                metric = "trainingTime";
                break;

            case 3:
                metric = "timestamp";
                break;

            case 4:
                metric = "id";
                break;

            default:
                System.out.println("Invalid sorting option.");
                return;
        }

        List<Experiment> sorted = tracker.sortBy(metric);

        System.out.println("\n--- Sorted Experiments ---");

        for (Experiment experiment : sorted) {
            printExperiment(experiment);
        }
    }

    /**
     * Exports experiments to a CSV file.
     */
    private static void exportCSV() throws IOException, InvalidSettingException {

        System.out.println("\n--- Export Experiments ---");

        List<Experiment> experiments = tracker.getAll();

        if (experiments.isEmpty()) {
            System.out.println("There are no experiments to export.");
            return;
        }

        String fileName = readLine(
                "Enter CSV file name (default: experiments.csv): ");

        if (fileName.isEmpty()) {
            fileName = "experiments.csv";
        }

        Path path = CsvExporter.export(fileName, experiments);

        System.out.println("Exported " + experiments.size()
                + (experiments.size() == 1 ? " experiment to " : " experiments to ") + path);
    }

    /**
     * Reads one trimmed line, or stops the program if the input has ended.
     */
    private static String readLine(String prompt) {

        System.out.print(prompt);

        if (!INPUT.hasNextLine()) {
            throw new IllegalStateException(
                    "No console input available. Please restart the application.");
        }

        return INPUT.nextLine().trim();
    }

    /**
     * Reads an integer safely.
     */
    private static int readInt(String prompt) {

        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    /**
     * Reads a long integer safely.
     */
    private static long readLong(String prompt) {

        while (true) {
            try {
                return Long.parseLong(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    /**
     * Reads a decimal number safely.
     */
    private static double readDouble(String prompt) {

        while (true) {
            try {
                return Double.parseDouble(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid decimal number.");
            }
        }
    }
}
