package mlet;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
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
import mlet.storage.ExperimentStorage;
import mlet.storage.FileExperimentStorage;
import mlet.tracker.Experiment;
import mlet.tracker.ExperimentTracker;
import mlet.tracker.Metrics;

/**
 * Entry point of the ML Experiment Tracker application.
 */
public class Main {

    private static final Scanner INPUT = new Scanner(System.in);

    private static ExperimentTracker tracker;

    public static void main(String[] args) {

        System.out.println("=== ML Experiment Tracker (MLET) ===");

        try {
            ExperimentStorage storage =
                    new FileExperimentStorage("data/experiments.txt");

            tracker = new ExperimentTracker(storage);

            System.out.println("Experiment tracker initialized.");

            runMenu();

        } catch (IOException e) {
            System.out.println(
                    "Could not initialize experiment storage: "
                            + e.getMessage());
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

        while (splitRatio <= 0.0 || splitRatio >= 1.0) {
            System.out.println("Ratio must be between 0 and 1.");
            splitRatio = readDouble("Enter training split ratio: ");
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
                experiment.getId(), experiment.getTimestamp());
        System.out.printf("  Dataset:       %s%n", experiment.getDatasetName());
        System.out.printf("  Model:         %s %s%n",
                experiment.getModelName(), experiment.getParameters());
        System.out.printf("  Split / seed:  %.2f / %d%n",
                experiment.getSplitRatio(), experiment.getSeed());
        Metrics metrics = experiment.getMetrics();
        System.out.printf("  Accuracy:      %s%n", formatMetric(metrics.getAccuracy()));
        if (metrics.hasConfusionMatrix()) {
            System.out.printf("  Correct:       %d of %d%n",
                    metrics.getCorrectCount(), metrics.getTotalCount());
        }
        System.out.printf("  Precision:     %s%n", formatMetric(metrics.getPrecision()));
        System.out.printf("  Recall:        %s%n", formatMetric(metrics.getRecall()));
        System.out.printf("  F1-score:      %s%n", formatMetric(metrics.getF1()));
        System.out.printf("  Training time: %d ms%n",
                experiment.getTrainingTimeMillis());

        if (!experiment.getNotes().isEmpty()) {
            System.out.printf("  Notes:         %s%n", experiment.getNotes());
        }
    }

    /**
     * Formats a metric with four decimals, or "n/a" for old records without it.
     */
    private static String formatMetric(double value) {
        return Double.isNaN(value) ? "n/a" : String.format("%.4f", value);
    }

    /**
     * Compares two experiments.
     */
    private static void compareExperiments() throws ExperimentNotFoundException {

        System.out.println("\n--- Compare Experiments ---");

        if (tracker.getAll().size() < 2) {
            System.out.println(
                    "At least two experiments are required.");
            return;
        }

        int firstId = readInt("Enter first experiment ID: ");
        int secondId = readInt("Enter second experiment ID: ");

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
        System.out.printf("%-20s %-22s %-22s%n", "Parameters",
                first.getParameters(), second.getParameters());
        System.out.printf("%-20s %-22s %-22s%n", "Dataset",
                first.getDatasetName(), second.getDatasetName());
        System.out.printf("%-20s %-22.2f %-22.2f%n", "Split ratio",
                first.getSplitRatio(), second.getSplitRatio());
        System.out.printf("%-20s %-22d %-22d%n", "Seed",
                first.getSeed(), second.getSeed());
        Metrics a = first.getMetrics();
        Metrics b = second.getMetrics();
        System.out.printf("%-20s %-22s %-22s%n", "Accuracy",
                formatMetric(a.getAccuracy()), formatMetric(b.getAccuracy()));
        System.out.printf("%-20s %-22s %-22s%n", "Precision (macro)",
                formatMetric(a.getPrecision()), formatMetric(b.getPrecision()));
        System.out.printf("%-20s %-22s %-22s%n", "Recall (macro)",
                formatMetric(a.getRecall()), formatMetric(b.getRecall()));
        System.out.printf("%-20s %-22s %-22s%n", "F1-score (macro)",
                formatMetric(a.getF1()), formatMetric(b.getF1()));
        System.out.printf("%-20s %-22d %-22d%n", "Training time (ms)",
                first.getTrainingTimeMillis(),
                second.getTrainingTimeMillis());

        System.out.println();
        System.out.println(describeBetter(first, second));
        System.out.println("================================");
    }

    /**
     * Says which experiment has the higher F1-score.
     */
    private static String describeBetter(Experiment first, Experiment second) {

        if (!first.getDatasetName().equals(second.getDatasetName())) {
            return "Better F1-score: not compared, the datasets are different";
        }

        double firstF1 = first.getMetrics().getF1();
        double secondF1 = second.getMetrics().getF1();

        if (Double.isNaN(firstF1) || Double.isNaN(secondF1)) {
            return "Better F1-score: not available for old experiments";
        }
        if (Math.abs(firstF1 - secondF1) < 1e-9) {
            return "Better F1-score: tie";
        }

        int betterId = firstF1 > secondF1 ? first.getId() : second.getId();
        return "Better F1-score: Experiment " + betterId;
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

        String name = readLine("Enter search name: ");

        List<Experiment> results;

        switch (choice) {

            case 1:
                results = tracker.searchByModel(name);
                break;

            case 2:
                results = tracker.searchByDataset(name);
                break;

            default:
                System.out.println("Invalid search option.");
                return;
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
        System.out.println("1. Accuracy");
        System.out.println("2. Training time");
        System.out.println("3. Timestamp");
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
    private static void exportCSV() throws IOException {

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

        StringBuilder csv = new StringBuilder();

        csv.append("ID,Timestamp,Dataset,Model,Parameters,Accuracy,Precision,Recall,F1,")
                .append("TrainingTimeMillis,SplitRatio,Seed,Notes\n");

        for (Experiment experiment : experiments) {

            StringBuilder parameters = new StringBuilder();

            for (Map.Entry<String, String> entry : experiment.getParameters().entrySet()) {

                if (parameters.length() > 0) {
                    parameters.append("; ");
                }

                parameters.append(entry.getKey())
                        .append("=")
                        .append(entry.getValue());
            }

            csv.append(experiment.getId()).append(",")
                    .append(csvEscape(
                            experiment.getTimestamp().toString())).append(",")
                    .append(csvEscape(
                            experiment.getDatasetName())).append(",")
                    .append(csvEscape(
                            experiment.getModelName())).append(",")
                    .append(csvEscape(parameters.toString())).append(",")
                    .append(csvMetric(experiment.getMetrics().getAccuracy())).append(",")
                    .append(csvMetric(experiment.getMetrics().getPrecision())).append(",")
                    .append(csvMetric(experiment.getMetrics().getRecall())).append(",")
                    .append(csvMetric(experiment.getMetrics().getF1())).append(",")
                    .append(experiment.getTrainingTimeMillis()).append(",")
                    .append(experiment.getSplitRatio()).append(",")
                    .append(experiment.getSeed()).append(",")
                    .append(csvEscape(experiment.getNotes()))
                    .append("\n");
        }

        Path path = Path.of(fileName);

        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        Files.writeString(path, csv.toString());

        System.out.println(
                "Successfully exported " + experiments.size()
                        + " experiments to " + path.toAbsolutePath());
    }

    /**
     * Writes a metric for CSV, leaving the cell empty when it is not available.
     */
    private static String csvMetric(double value) {
        return Double.isNaN(value) ? "" : String.valueOf(value);
    }

    /**
     * Escapes a CSV field.
     */
    private static String csvEscape(String value) {

        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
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
