package com.damgoodsoftware.email.sender;

import com.damgoodsoftware.email.EmailMessage;
import com.damgoodsoftware.email.EmailSender;
import com.damgoodsoftware.email.EmailSendingException;
import com.damgoodsoftware.email.autoconfigure.EmailProperties;
import jakarta.mail.MessagingException;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;

/**
 * Sends DamGood email messages through Spring's configured {@link JavaMailSender}.
 */
public final class JavaMailEmailSender implements EmailSender {

    private final JavaMailSender javaMailSender;

    private final EmailProperties properties;

    public JavaMailEmailSender(JavaMailSender javaMailSender, EmailProperties properties) {
        this.javaMailSender = javaMailSender;
        this.properties = properties;
    }

    @Override
    public void send(EmailMessage email) {
        try {
            javaMailSender.send(EmailMimeMessageFactory.create(email, properties, javaMailSender.createMimeMessage()));
        } catch (MessagingException | java.io.UnsupportedEncodingException | MailException exception) {
            throw new EmailSendingException("Spring Mail could not accept the email for sending", exception);
        }
    }
}
