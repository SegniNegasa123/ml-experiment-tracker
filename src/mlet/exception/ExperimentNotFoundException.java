package mlet.exception;

/**
 * Exception thrown when a requested experiment
 * cannot be found.
 */
public class ExperimentNotFoundException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Creates an ExperimentNotFoundException with a message.
     *
     * @param message explanation of the missing experiment
     */
    public ExperimentNotFoundException(String message) {
        super(message);
    }
}
