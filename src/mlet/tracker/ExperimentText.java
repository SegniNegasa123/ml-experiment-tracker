package mlet.tracker;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Turns experiment values into text. The console menu and the window both use it.
 */
public final class ExperimentText {

    /** Shows times in the time zone of the computer. */
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    private ExperimentText() {
        // Utility class
    }

    /**
     * Formats a metric with four decimals, or "n/a" for old records without it.
     *
     * @param value the metric value
     * @return the text to show
     */
    public static String metric(double value) {
        return Double.isNaN(value) ? "n/a" : String.format("%.4f", value);
    }

    /**
     * Writes the model settings, for example "k=5", or "" if there are none.
     *
     * @param experiment the experiment to describe
     * @return the settings as text
     */
    public static String parameters(Experiment experiment) {
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, String> entry : experiment.getParameters().entrySet()) {
            if (text.length() > 0) {
                text.append("; ");
            }
            text.append(entry.getKey()).append("=").append(entry.getValue());
        }
        return text.toString();
    }

    /**
     * Formats the training time. Small datasets often train in less than one millisecond.
     *
     * @param experiment the experiment to describe
     * @return the training time as text
     */
    public static String trainingTime(Experiment experiment) {
        long millis = experiment.getTrainingTimeMillis();
        return millis == 0 ? "less than 1 ms" : millis + " ms";
    }

    /**
     * Formats the date and time of an experiment.
     *
     * @param experiment the experiment to describe
     * @return the local date and time
     */
    public static String dateTime(Experiment experiment) {
        return DATE_TIME.format(experiment.getTimestamp());
    }

    /**
     * Says which experiment has the higher F1-score.
     *
     * @param first  one experiment
     * @param second another experiment
     * @return a short sentence with the result
     */
    public static String better(Experiment first, Experiment second) {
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
}
