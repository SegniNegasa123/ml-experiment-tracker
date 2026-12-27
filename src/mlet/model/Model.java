package mlet.model;

import java.util.Map;
import mlet.data.Dataset;

/**
 * A classification algorithm that can be trained and then used to predict
 * labels.
 */
public interface Model {

    /** @return the display name of the model, for example "k-NN" */
    String getName();

    /**
     * Trains the model.
     *
     * @param trainData the training samples
     */
    void train(Dataset trainData);

    /**
     * Predicts the class label of one sample.
     *
     * @param features the feature values of the sample
     * @return the predicted label
     */
    String predict(double[] features);

    /** @return the settings of this model, for example {"k": "5"} */
    Map<String, String> getParameters();
}
