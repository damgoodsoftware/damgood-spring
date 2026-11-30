package com.damgoodsoftware.email;

/**
 * An email message addressed to one recipient and associated with a sending source.
 *
 * @param recipient the recipient's email address
 * @param subject   the email subject
 * @param body      the message body
 * @param source    the configured sending identity for this message
 */
public record EmailMessage(String recipient, String subject, EmailBody body, EmailSource source) {

    public EmailMessage {
        if (recipient == null || recipient.isBlank()) {
            throw new IllegalArgumentException("recipient must not be blank");
        }
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("subject must not be blank");
        }
        if (body == null) {
            throw new IllegalArgumentException("body must not be null");
        }
        if (source == null) {
            throw new IllegalArgumentException("source must not be null");
        }
    }
}
