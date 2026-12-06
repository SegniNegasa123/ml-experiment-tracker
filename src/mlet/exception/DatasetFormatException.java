
package mlet.exception;

/**
 * Exception thrown when a dataset CSV file is missing
 * or has an invalid format.
 */
public class DatasetFormatException extends Exception {

    /**
     * Creates a DatasetFormatException with a message.
     *
     * @param message explanation of the dataset error
     */
    public DatasetFormatException(String message) {
        super(message);
    }
}
