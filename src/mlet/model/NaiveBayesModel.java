package mlet.model;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import mlet.data.Dataset;

/**
 * Gaussian Naive Bayes classifier. Scores each class with
 * log prior + sum of log Gaussian densities, and picks the highest.
 */
public class NaiveBayesModel extends BaseModel {
    private static final double EPSILON = 1e-9;

    private Map<String, double[]> means;
    private Map<String, double[]> variances;
    private Map<String, Double> logPriors;
    private int featureCount;

    /** Creates a Gaussian Naive Bayes model. */
    public NaiveBayesModel() {
        super("Naive Bayes");
    }

    @Override
    public void train(Dataset trainData) {
        validateTrainingData(trainData);
        double[][] features = trainData.getFeatures();
        String[] labels = trainData.getLabels();
        featureCount = features[0].length;
        int total = labels.length;

        // TreeMap gives a fixed class order, so ties are broken alphabetically.
        Map<String, Integer> counts = new TreeMap<>();
        Map<String, double[]> sums = new TreeMap<>();
        for (int i = 0; i < total; i++) {
            counts.merge(labels[i], 1, Integer::sum);
            double[] sum = sums.computeIfAbsent(labels[i], c -> new double[featureCount]);
            for (int j = 0; j < featureCount; j++) {
                sum[j] += features[i][j];
            }
        }

        means = new TreeMap<>();
        variances = new TreeMap<>();
        logPriors = new TreeMap<>();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            String label = entry.getKey();
            int count = entry.getValue();
            double[] mean = sums.get(label);
            for (int j = 0; j < featureCount; j++) {
                mean[j] /= count;
            }
            means.put(label, mean);
            logPriors.put(label, Math.log((double) count / total));
            variances.put(label, new double[featureCount]);
        }

        for (int i = 0; i < total; i++) {
            double[] mean = means.get(labels[i]);
            double[] variance = variances.get(labels[i]);
            for (int j = 0; j < featureCount; j++) {
                double d = features[i][j] - mean[j];
                variance[j] += d * d;
            }
        }
        for (Map.Entry<String, double[]> entry : variances.entrySet()) {
            int count = counts.get(entry.getKey());
            double[] variance = entry.getValue();
            for (int j = 0; j < featureCount; j++) {
                variance[j] = variance[j] / count + EPSILON;
            }
        }
        markTrained();
    }

    @Override
    public String predict(double[] features) {
        requireTrained();
        validateSample(features, featureCount);

        String best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (String label : logPriors.keySet()) {
            double score = logPriors.get(label);
            double[] mean = means.get(label);
            double[] variance = variances.get(label);
            for (int j = 0; j < featureCount; j++) {
                double d = features[j] - mean[j];
                score += -0.5 * Math.log(2 * Math.PI * variance[j])
                        - (d * d) / (2 * variance[j]);
            }
            if (best == null || score > bestScore) {
                best = label;
                bestScore = score;
            }
        }
        return best;
    }

    @Override
    public Map<String, String> getParameters() {
        return Collections.emptyMap();
    }
}
