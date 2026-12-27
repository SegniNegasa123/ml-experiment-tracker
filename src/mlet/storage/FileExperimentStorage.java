package mlet.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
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
 */
public class FileExperimentStorage implements ExperimentStorage {

    private final Path filePath;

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

            lines.add(line);
        }

        Path absolutePath = filePath.toAbsolutePath();
        Path parent = absolutePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path tempFile = Files.createTempFile(
                parent,
                "experiments-",
                ".tmp");

        try {
            Files.write(tempFile, lines, StandardCharsets.UTF_8);

            try {
                Files.move(
                        tempFile,
                        absolutePath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(
                        tempFile,
                        absolutePath,
                        StandardCopyOption.REPLACE_EXISTING);
            }

        } finally {
            Files.deleteIfExists(tempFile);
        }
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

            if (fields.length != 10) {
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
                        Metrics.fromAccuracy(
                                Double.parseDouble(fields[7])),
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