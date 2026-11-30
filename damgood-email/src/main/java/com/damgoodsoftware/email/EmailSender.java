package com.damgoodsoftware.email;

/**
 * Sends an email using the application's configured transport.
 */
public interface EmailSender {

    /**
     * Attempts to send the message. Returning means the configured transport accepted the send request; it does not
     * guarantee delivery to the recipient's inbox.
     *
     * @param message the message to send
     * @throws EmailSendingException if the transport cannot accept the message
     */
    void send(EmailMessage message);
}
