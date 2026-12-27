package mlet.model;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import mlet.data.Dataset;

/**
 * k-Nearest Neighbors classifier using Euclidean distance on min-max scaled
 * features. Ties in the vote go to the label of the nearest tied neighbor.
 */
public class KNNModel extends BaseModel {
    private final int k;
    private double[][] trainFeatures;
    private String[] trainLabels;
    private double[] min;
    private double[] range;

    /**
     * Creates a k-NN model.
     *
     * @param k the number of neighbors that vote
     * @throws IllegalArgumentException if k is less than 1
     */
    public KNNModel(int k) {
        super("k-NN");
        if (k < 1) {
            throw new IllegalArgumentException("k must be at least 1.");
        }
        this.k = k;
    }

    @Override
    public void train(Dataset trainData) {
        validateTrainingData(trainData);
        double[][] raw = trainData.getFeatures();
        if (k > raw.length) {
            throw new IllegalArgumentException(
                    "k is " + k + ", but there are only " + raw.length + " training samples.");
        }
        int featureCount = raw[0].length;
        min = new double[featureCount];
        range = new double[featureCount];
        for (int j = 0; j < featureCount; j++) {
            double lo = Double.POSITIVE_INFINITY;
            double hi = Double.NEGATIVE_INFINITY;
            for (double[] row : raw) {
                lo = Math.min(lo, row[j]);
                hi = Math.max(hi, row[j]);
            }
            min[j] = lo;
            range[j] = hi - lo;
        }
        trainFeatures = new double[raw.length][];
        for (int i = 0; i < raw.length; i++) {
            trainFeatures[i] = scale(raw[i]);
        }
        trainLabels = trainData.getLabels().clone();
        markTrained();
    }

    @Override
    public String predict(double[] features) {
        requireTrained();
        validateSample(features, min.length);
        double[] query = scale(features);

        int n = trainFeatures.length;
        double[] distances = new double[n];
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) {
            distances[i] = squaredDistance(query, trainFeatures[i]);
            order[i] = i;
        }
        // Stable sort: equal distances keep training order, so results are reproducible.
        Arrays.sort(order, (a, b) -> Double.compare(distances[a], distances[b]));

        Map<String, Integer> votes = new LinkedHashMap<>();
        for (int i = 0; i < k; i++) {
            votes.merge(trainLabels[order[i]], 1, Integer::sum);
        }

        // LinkedHashMap keeps nearest-first order, so a strict ">" gives the nearest tied label.
        String best = null;
        int bestVotes = 0;
        for (Map.Entry<String, Integer> entry : votes.entrySet()) {
            if (entry.getValue() > bestVotes) {
                best = entry.getKey();
                bestVotes = entry.getValue();
            }
        }
        return best;
    }

    @Override
    public Map<String, String> getParameters() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("k", String.valueOf(k));
        return params;
    }

    /** Scales a sample to the 0..1 range seen in training; constant features become 0. */
    private double[] scale(double[] row) {
        double[] scaled = new double[row.length];
        for (int j = 0; j < row.length; j++) {
            scaled[j] = range[j] == 0 ? 0.0 : (row[j] - min[j]) / range[j];
        }
        return scaled;
    }

    private static double squaredDistance(double[] a, double[] b) {
        double sum = 0.0;
        for (int j = 0; j < a.length; j++) {
            double d = a[j] - b[j];
            sum += d * d;
        }
        return sum;
    }
}
