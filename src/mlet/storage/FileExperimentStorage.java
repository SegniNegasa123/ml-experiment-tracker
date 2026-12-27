package mlet.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import mlet.tracker.Experiment;
import mlet.tracker.Metrics;

/**
 * Saves and loads experiment records using a plain-text file.
 *
 * <p>Each line is one experiment with tab-separated fields. New records have 12 fields.
 * Old records have 10 fields because they only stored the accuracy, and they still load.
 */
public class FileExperimentStorage implements ExperimentStorage {

    private static final int OLD_FIELD_COUNT = 10;
    private static final int FIELD_COUNT = 12;

    private final Path filePath;

    /**
     * Creates a storage that uses the given file.
     *
     * @param fileName path of the file to save to and load from
     * @throws IllegalArgumentException if the file name is null or blank
     */
    public FileExperimentStorage(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException(
                    "File name must not be empty.");
        }

        this.filePath = Path.of(fileName);
    }

    /**
     * Encodes text safely for storage.
     */
    private String encode(String value) {
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Decodes stored text.
     */
    private String decode(String value) {
        return new String(
                Base64.getUrlDecoder().decode(value),
                StandardCharsets.UTF_8);
    }

    @Override
    public void save(List<Experiment> experiments) throws IOException {

        if (experiments == null) {
            throw new IllegalArgumentException(
                    "Experiments list must not be null.");
        }

        List<String> lines = new ArrayList<>();

        for (Experiment experiment : experiments) {

            StringBuilder parameters = new StringBuilder();

            for (Map.Entry<String, String> entry
                    : experiment.getParameters().entrySet()) {

                if (parameters.length() > 0) {
                    parameters.append(",");
                }

                parameters.append(encode(entry.getKey()))
                        .append("=")
                        .append(encode(entry.getValue()));
            }

            String line = String.join("\t",
                    String.valueOf(experiment.getId()),
                    encode(experiment.getTimestamp().toString()),
                    encode(experiment.getDatasetName()),
                    encode(experiment.getModelName()),
                    parameters.toString(),
                    String.valueOf(experiment.getSplitRatio()),
                    String.valueOf(experiment.getSeed()),
                    String.valueOf(experiment.getMetrics().getAccuracy()),
                    String.valueOf(experiment.getTrainingTimeMillis()),
                    encode(experiment.getNotes()));

            Metrics metrics = experiment.getMetrics();
            if (metrics.hasConfusionMatrix()) {
                line = line + "\t" + writeLabels(metrics.getLabels())
                        + "\t" + writeMatrix(metrics.getConfusionMatrix());
            }

            lines.add(line);
        }

        Path parent = filePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        // Write to a temporary file first, so a crash cannot damage the saved experiments.
        Path temporary = Path.of(filePath + ".tmp");
        Files.write(temporary, lines, StandardCharsets.UTF_8);
        Files.move(temporary, filePath, StandardCopyOption.REPLACE_EXISTING);
    }

    /** Joins the encoded class names with commas. */
    private String writeLabels(String[] labels) {
        List<String> encoded = new ArrayList<>();
        for (String label : labels) {
            encoded.add(encode(label));
        }
        return String.join(",", encoded);
    }

    /** Writes the matrix as text, for example "7,0,0;0,9,1;0,1,12". */
    private String writeMatrix(int[][] matrix) {
        List<String> rows = new ArrayList<>();
        for (int[] row : matrix) {
            List<String> counts = new ArrayList<>();
            for (int count : row) {
                counts.add(String.valueOf(count));
            }
            rows.add(String.join(",", counts));
        }
        return String.join(";", rows);
    }

    /** Rebuilds the metrics from the fields of one saved line. */
    private Metrics readMetrics(String[] fields) {
        if (fields.length == OLD_FIELD_COUNT) {
            return Metrics.fromAccuracy(Double.parseDouble(fields[7]));
        }

        String[] labels = fields[10].split(",");
        for (int i = 0; i < labels.length; i++) {
            labels[i] = decode(labels[i]);
        }

        String[] rows = fields[11].split(";");
        int[][] matrix = new int[rows.length][];
        for (int i = 0; i < rows.length; i++) {
            String[] counts = rows[i].split(",");
            matrix[i] = new int[counts.length];
            for (int j = 0; j < counts.length; j++) {
                matrix[i][j] = Integer.parseInt(counts[j]);
            }
        }
        return Metrics.fromConfusionMatrix(labels, matrix);
    }

    @Override
    public List<Experiment> load() throws IOException {

        List<Experiment> experiments = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return experiments;
        }

        List<String> lines = Files.readAllLines(
                filePath, StandardCharsets.UTF_8);

        int lineNumber = 0;

        for (String line : lines) {

            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            String[] fields = line.split("\t", -1);

            if (fields.length != OLD_FIELD_COUNT && fields.length != FIELD_COUNT) {
                throw new IOException(
                        "Invalid experiment record at line " + lineNumber);
            }

            try {

                Map<String, String> parameters = new HashMap<>();

                if (!fields[4].isEmpty()) {

                    for (String parameter : fields[4].split(",")) {

                        String[] pair = parameter.split("=", 2);

                        if (pair.length != 2) {
                            throw new IllegalArgumentException(
                                    "Invalid model parameter.");
                        }

                        parameters.put(
                                decode(pair[0]),
                                decode(pair[1]));
                    }
                }

                Experiment experiment = new Experiment(
                        Integer.parseInt(fields[0]),
                        Instant.parse(decode(fields[1])),
                        decode(fields[2]),
                        decode(fields[3]),
                        parameters,
                        Double.parseDouble(fields[5]),
                        Long.parseLong(fields[6]),
                        readMetrics(fields),
                        Long.parseLong(fields[8]),
                        decode(fields[9]));

                experiments.add(experiment);

            } catch (DateTimeParseException | IllegalArgumentException e) {

                throw new IOException(
                        "Could not read experiment record at line "
                                + lineNumber, e);
            }
        }

        return experiments;
    }
}
