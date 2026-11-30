package com.damgoodsoftware.email.sender;

import com.damgoodsoftware.email.EmailMessage;
import com.damgoodsoftware.email.EmailSender;
import com.damgoodsoftware.email.EmailSendingException;
import com.damgoodsoftware.email.autoconfigure.EmailProperties;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

/**
 * Sends DamGood email messages using the Google Gmail API.
 */
public final class GmailApiEmailSender implements EmailSender {

    private final Gmail gmail;

    private final EmailProperties properties;

    public GmailApiEmailSender(Gmail gmail, EmailProperties properties) {
        this.gmail = gmail;
        this.properties = properties;
    }

    @Override
    public void send(EmailMessage email) {
        try {
            MimeMessage mimeMessage = EmailMimeMessageFactory.create(email, properties);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            mimeMessage.writeTo(output);
            String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(output.toByteArray());
            gmail.users().messages().send("me", new Message().setRaw(raw)).execute();
        } catch (MessagingException | IOException exception) {
            throw new EmailSendingException("Gmail API could not accept the email for sending", exception);
        }
    }
}
