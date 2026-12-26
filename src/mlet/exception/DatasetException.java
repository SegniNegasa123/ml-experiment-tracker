package mlet.exception;

/**
 * Thrown when a dataset cannot be read, parsed, or validated.
 */
public class DatasetException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Creates a dataset exception with a detail message.
     *
     * @param message description of the dataset error
     */
    public DatasetException(String message) {
        super(message);
    }

    /**
     * Creates a dataset exception with a detail message and underlying cause.
     *
     * @param message description of the dataset error
     * @param cause   the original exception that triggered this error
     */
    public DatasetException(String message, Throwable cause) {
        super(message, cause);
    }
}
