package mlet;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import mlet.data.CsvLoader;
import mlet.data.Dataset;
import mlet.exception.DatasetException;
import mlet.exception.DatasetFormatException;
import mlet.exception.ExperimentNotFoundException;
import mlet.model.KNNModel;
import mlet.storage.FileExperimentStorage;
import mlet.tracker.Experiment;
import mlet.tracker.ExperimentTracker;
import mlet.tracker.Metrics;

/**
 * Simple tests that run without any library. Run them from the project root folder.
 */
public class MletTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("mlet-test");

        testMetrics();
        testCsvLoader(folder);
        testStorage(folder);
        testTracker(folder);

        System.out.println();
        System.out.println("Passed: " + passed + ", Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    /** Uses a small example that can be checked by hand. */
    private static void testMetrics() {
        String[] actual = {"cat", "cat", "cat", "dog", "dog"};
        String[] predicted = {"cat", "cat", "dog", "dog", "dog"};
        Metrics metrics = Metrics.evaluate(actual, predicted);

        check("accuracy is 4/5", close(metrics.getAccuracy(), 0.8));
        check("precision is (1 + 2/3) / 2", close(metrics.getPrecision(), 5.0 / 6.0));
        check("recall is (2/3 + 1) / 2", close(metrics.getRecall(), 5.0 / 6.0));
        check("F1 is (0.8 + 0.8) / 2", close(metrics.getF1(), 0.8));
        check("one cat was predicted as dog", metrics.getConfusionMatrix()[0][1] == 1);
        check("no dog was predicted as cat", metrics.getConfusionMatrix()[1][0] == 0);
    }

    private static void testCsvLoader(Path folder) throws IOException, DatasetException {
        Dataset iris = CsvLoader.load("data/iris.csv");
        check("iris has 150 samples", iris.size() == 150);
        check("iris has 4 features", iris.getFeatureCount() == 4);

        Path badFile = folder.resolve("bad.csv");
        Files.writeString(badFile, "x,y,label\n1.0,2.0,a\n1.0,hello,b\n");
        boolean rejected = false;
        try {
            CsvLoader.load(badFile.toString());
        } catch (DatasetFormatException e) {
            rejected = e.getMessage().contains("Line 3");
        }
        check("bad row is rejected with its line number", rejected);

        boolean missing = false;
        try {
            CsvLoader.load(folder.resolve("missing.csv").toString());
        } catch (DatasetException e) {
            missing = true;
        }
        check("missing file is reported", missing);
    }

    private static void testStorage(Path folder) throws IOException, DatasetException {
        String file = folder.resolve("saved.txt").toString();
        ExperimentTracker tracker = new ExperimentTracker(new FileExperimentStorage(file));
        Experiment original = tracker.runExperiment(
                CsvLoader.load("data/iris.csv"), new KNNModel(5), 0.8, 42, "note\twith tab");

        List<Experiment> loaded = new FileExperimentStorage(file).load();
        check("one experiment is loaded", loaded.size() == 1);
        Experiment copy = loaded.get(0);
        check("F1 is the same after loading",
                close(copy.getMetrics().getF1(), original.getMetrics().getF1()));
        check("confusion matrix is the same after loading",
                copy.getMetrics().formatConfusionMatrix()
                        .equals(original.getMetrics().formatConfusionMatrix()));
        check("notes and parameters are the same after loading",
                copy.getNotes().equals("note\twith tab")
                        && copy.getParameters().equals(original.getParameters()));

        // An old record has only the first 10 fields.
        String[] fields = Files.readString(Path.of(file)).trim().split("\t");
        String oldLine = String.join("\t", List.of(fields).subList(0, 10));
        Path oldFile = folder.resolve("old.txt");
        Files.writeString(oldFile, oldLine + "\n");
        Metrics oldMetrics = new FileExperimentStorage(oldFile.toString())
                .load().get(0).getMetrics();
        check("old record still loads its accuracy",
                close(oldMetrics.getAccuracy(), original.getMetrics().getAccuracy())
                        && !oldMetrics.hasConfusionMatrix());

        Path damaged = folder.resolve("damaged.txt");
        Files.writeString(damaged, "this is not an experiment\n");
        boolean rejected = false;
        try {
            new FileExperimentStorage(damaged.toString()).load();
        } catch (IOException e) {
            rejected = e.getMessage().contains("line 1");
        }
        check("damaged file is rejected with its line number", rejected);
    }

    private static void testTracker(Path folder) throws Exception {
        String file = folder.resolve("tracker.txt").toString();
        ExperimentTracker tracker = new ExperimentTracker(new FileExperimentStorage(file));
        Dataset iris = CsvLoader.load("data/iris.csv");

        Experiment first = tracker.runExperiment(iris, new KNNModel(5), 0.8, 42, "");
        Experiment second = tracker.runExperiment(iris, new KNNModel(5), 0.8, 42, "");
        check("same seed gives the same accuracy", close(
                first.getMetrics().getAccuracy(), second.getMetrics().getAccuracy()));
        check("experiment is found by ID", tracker.getById(2).getId() == 2);

        boolean notFound = false;
        try {
            tracker.getById(99);
        } catch (ExperimentNotFoundException e) {
            notFound = true;
        }
        check("unknown ID throws ExperimentNotFoundException", notFound);
    }

    private static boolean close(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "[PASS] " : "[FAIL] ") + name);
        if (ok) {
            passed++;
        } else {
            failed++;
        }
    }
}
