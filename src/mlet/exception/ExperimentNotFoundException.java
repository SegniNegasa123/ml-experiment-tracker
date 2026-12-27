
package mlet.exception;

/**
 * Exception thrown when a requested experiment
 * cannot be found.
 */
public class ExperimentNotFoundException extends Exception {

    /**
     * Creates an ExperimentNotFoundException with a message.
     *
     * @param message explanation of the missing experiment
     */
    public ExperimentNotFoundException(String message) {
        super(message);
    }
}
