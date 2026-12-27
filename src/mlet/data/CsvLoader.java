package mlet.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import mlet.exception.DatasetException;
import mlet.exception.DatasetFormatException;

/**
 * Loads {@link Dataset} instances from comma-separated value (CSV) files.
 * Numeric feature columns must appear first and the class label must be the last column.
 */
public final class CsvLoader {

    private CsvLoader() {
        // Utility class
    }

    /**
     * Reads a CSV file into a {@link Dataset}. Blank lines are skipped, and an optional header
     * row is detected and skipped automatically.
     *
     * @param path path to the CSV file
     * @return the loaded dataset
     * @throws DatasetFormatException if the file is empty or contains invalid rows
     * @throws DatasetException       if the file cannot be read
     */
    public static Dataset load(String path) throws DatasetException {
        if (path == null || path.isBlank()) {
            throw new DatasetException("Dataset file path must not be null or blank.");
        }

        Path filePath = Path.of(path);
        List<double[]> featureRows = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int expectedColumns = -1;
        boolean checkedHeader = false;

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String rawLine;
            int lineNumber = 0;

            while ((rawLine = reader.readLine()) != null) {
                lineNumber++;
                String line = lineNumber == 1 ? stripBom(rawLine) : rawLine;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] fields = line.split(",", -1);
                for (int i = 0; i < fields.length; i++) {
                    fields[i] = fields[i].trim();
                }

                if (fields.length < 2) {
                    throw new DatasetFormatException(
                            "Line " + lineNumber + ": expected at least 2 columns "
                                    + "(features and label), but found " + fields.length + ".");
                }

                if (!checkedHeader) {
                    checkedHeader = true;
                    expectedColumns = fields.length;
                    // Header detection: if the last-but-one field is not numeric, skip this row.
                    if (!isFiniteDouble(fields[fields.length - 2])) {
                        continue;
                    }
                } else if (fields.length != expectedColumns) {
                    throw new DatasetFormatException(
                            "Line " + lineNumber + ": expected " + expectedColumns
                                    + " columns, but found " + fields.length + ".");
                }

                int featureCount = expectedColumns - 1;
                double[] row = new double[featureCount];
                for (int i = 0; i < featureCount; i++) {
                    row[i] = parseFeature(fields[i], lineNumber, i + 1);
                }

                String label = fields[fields.length - 1];
                if (label.isEmpty()) {
                    throw new DatasetFormatException(
                            "Line " + lineNumber + ": class label in column "
                                    + expectedColumns + " must not be empty.");
                }

                featureRows.add(row);
                labels.add(label);
            }
        } catch (NoSuchFileException e) {
            throw new DatasetException(
                    "Dataset file '" + path + "' was not found. "
                            + "Run the program from the main project folder.", e);
        } catch (IOException e) {
            throw new DatasetException(
                    "Failed to read dataset from '" + path + "': " + e.getMessage(), e);
        }

        if (featureRows.isEmpty()) {
            throw new DatasetFormatException(
                    "Dataset file '" + path + "' contains no data rows.");
        }

        double[][] featureArray = featureRows.toArray(new double[0][]);
        String[] labelArray = labels.toArray(new String[0]);
        return new Dataset(extractDatasetName(filePath), featureArray, labelArray);
    }

    private static double parseFeature(String value, int lineNumber, int columnNumber)
            throws DatasetException {
        if (value.isEmpty()) {
            throw new DatasetFormatException(
                    "Line " + lineNumber + ", column " + columnNumber
                            + ": missing numeric value.");
        }
        try {
            double parsed = Double.parseDouble(value);
            if (!Double.isFinite(parsed)) {
                throw new DatasetFormatException(
                        "Line " + lineNumber + ", column " + columnNumber
                                + ": feature value '" + value + "' must be a finite number.");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new DatasetFormatException(
                    "Line " + lineNumber + ", column " + columnNumber
                            + ": invalid numeric value '" + value + "'.", e);
        }
    }

    private static boolean isFiniteDouble(String value) {
        try {
            return Double.isFinite(Double.parseDouble(value));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static String stripBom(String line) {
        if (!line.isEmpty() && line.charAt(0) == '\uFEFF') {
            return line.substring(1);
        }
        return line;
    }

    private static String extractDatasetName(Path filePath) {
        Path fileNamePath = filePath.getFileName();
        String fileName = fileNamePath == null ? filePath.toString() : fileNamePath.toString();
        if (fileName.toLowerCase().endsWith(".csv") && fileName.length() > 4) {
            return fileName.substring(0, fileName.length() - 4);
        }
        return fileName;
    }
}
