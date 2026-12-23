package mlet.model;

import java.util.Collections;
import java.util.Map;
import mlet.data.Dataset;

/**
 * Shared behavior for all models: a name, a trained flag and input checks.
 */
public abstract class BaseModel implements Model {
    private final String name;
    private boolean trained;

    /**
     * Creates a model.
     *
     * @param name the display name of the model
     * @throws IllegalArgumentException if the name is null or blank
     */
    protected BaseModel(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Model name must not be empty.");
        }
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Map<String, String> getParameters() {
        return Collections.emptyMap();
    }

    /** @return true once {@code train} has completed successfully */
    public boolean isTrained() {
        return trained;
    }

    /**
     * Marks the model as trained. Subclasses call this at the end of {@code train}.
     */
    protected void markTrained() {
        trained = true;
    }

    /**
     * Checks that the model was trained.
     *
     * @throws IllegalStateException if {@code train} has not been called
     */
    protected void requireTrained() {
        if (!trained) {
            throw new IllegalStateException(name + " must be trained before predicting.");
        }
    }

    /**
     * Checks that training data is usable.
     *
     * @param data the training data
     * @throws IllegalArgumentException if the data is null or empty
     */
    protected void validateTrainingData(Dataset data) {
        if (data == null) {
            throw new IllegalArgumentException("Training data must not be null.");
        }
        if (data.size() == 0) {
            throw new IllegalArgumentException("Training data must not be empty.");
        }
    }

    /**
     * Checks that a query sample has the expected number of features.
     *
     * @param features the sample to check
     * @param expected the number of features the model was trained with
     * @throws IllegalArgumentException if the sample is null or has the wrong length
     */
    protected void validateSample(double[] features, int expected) {
        if (features == null) {
            throw new IllegalArgumentException("Sample must not be null.");
        }
        if (features.length != expected) {
            throw new IllegalArgumentException(
                    "Expected " + expected + " features but got " + features.length + ".");
        }
    }
}
