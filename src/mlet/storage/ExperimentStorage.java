package mlet.storage;

import java.io.IOException;
import java.util.List;

import mlet.tracker.Experiment;

/**
 * Defines methods for saving and loading experiment records.
 */
public interface ExperimentStorage {

    /**
     * Saves all experiment records.
     *
     * @param experiments experiments to save
     * @throws IOException if saving fails
     */
    void save(List<Experiment> experiments) throws IOException;

    /**
     * Loads previously saved experiment records.
     *
     * @return loaded experiments
     * @throws IOException if loading fails
     */
    List<Experiment> load() throws IOException;
}
