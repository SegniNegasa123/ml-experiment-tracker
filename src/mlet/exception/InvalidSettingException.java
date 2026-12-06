package mlet.exception;

/**
 * Exception thrown when an experiment setting
 * contains an invalid value.
 */
public class InvalidSettingException extends Exception {

    /**
     * Creates an InvalidSettingException with a message.
     *
     * @param message explanation of the invalid setting
     */
    public InvalidSettingException(String message) {
        super(message);
    }
}