package com.damgoodsoftware.email;

/**
 * Indicates that an email transport could not accept a message for sending.
 */
public class EmailSendingException extends RuntimeException {

    public EmailSendingException(String message) {
        super(message);
    }

    public EmailSendingException(String message, Throwable cause) {
        super(message, cause);
    }
}
