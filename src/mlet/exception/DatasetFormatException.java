package mlet.exception;

/**
 * Thrown when a dataset file exists but its content has an invalid format.
 */
public class DatasetFormatException extends DatasetException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates a DatasetFormatException with a message.
     *
     * @param message explanation of the format error
     */
    public DatasetFormatException(String message) {
        super(message);
    }

    /**
     * Creates a DatasetFormatException with a message and the original error.
     *
     * @param message explanation of the format error
     * @param cause   the original exception
     */
    public DatasetFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
