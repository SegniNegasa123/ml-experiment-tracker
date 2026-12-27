package mlet.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import mlet.exception.InvalidSettingException;
import mlet.tracker.Experiment;
import mlet.tracker.ExperimentText;
import mlet.tracker.Metrics;

/**
 * Exports experiments to a CSV file that Excel can open.
 */
public final class CsvExporter {

    private static final String DATA_FOLDER = "data";

    private CsvExporter() {
        // Utility class
    }

    /**
     * Writes all experiments to a CSV file. The ending ".csv" is added if it is missing.
     *
     * @param fileName    file to write
     * @param experiments experiments to export
     * @return the full path of the written file
     * @throws InvalidSettingException if the file is inside the data folder
     * @throws IOException             if the file cannot be written
     */
    public static Path export(String fileName, List<Experiment> experiments)
            throws IOException, InvalidSettingException {

        String name = fileName.toLowerCase().endsWith(".csv") ? fileName : fileName + ".csv";
        Path path = Path.of(name).toAbsolutePath().normalize();

        // The data folder holds the datasets, and an export there could overwrite them.
        if (path.startsWith(Path.of(DATA_FOLDER).toAbsolutePath().normalize())) {
            throw new InvalidSettingException(
                    "Choose a file outside the " + DATA_FOLDER + " folder.");
        }

        StringBuilder csv = new StringBuilder();
        csv.append("ID,Timestamp,Dataset,Model,Parameters,Accuracy,Precision,Recall,F1,")
                .append("TrainingTimeMillis,SplitRatio,Seed,Notes\n");

        for (Experiment experiment : experiments) {
            Metrics metrics = experiment.getMetrics();
            csv.append(experiment.getId()).append(",")
                    .append(escape(experiment.getTimestamp().toString())).append(",")
                    .append(escape(experiment.getDatasetName())).append(",")
                    .append(escape(experiment.getModelName())).append(",")
                    .append(escape(ExperimentText.parameters(experiment))).append(",")
                    .append(number(metrics.getAccuracy())).append(",")
                    .append(number(metrics.getPrecision())).append(",")
                    .append(number(metrics.getRecall())).append(",")
                    .append(number(metrics.getF1())).append(",")
                    .append(experiment.getTrainingTimeMillis()).append(",")
                    .append(experiment.getSplitRatio()).append(",")
                    .append(experiment.getSeed()).append(",")
                    .append(escape(experiment.getNotes()))
                    .append("\n");
        }

        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, csv.toString());
        } catch (IOException e) {
            throw new IOException("Could not write " + path
                    + ". Close the file if it is open, or choose another name.", e);
        }
        return path;
    }

    /** Writes a metric, leaving the cell empty when it is not available. */
    private static String number(double value) {
        return Double.isNaN(value) ? "" : String.valueOf(value);
    }

    /** Puts a text in quotes, so commas and quotes inside it cannot break the file. */
    private static String escape(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
