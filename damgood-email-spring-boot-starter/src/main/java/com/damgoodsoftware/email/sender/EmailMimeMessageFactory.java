package com.damgoodsoftware.email.sender;

import com.damgoodsoftware.email.EmailMessage;
import com.damgoodsoftware.email.autoconfigure.EmailProperties;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.util.StringUtils;

final class EmailMimeMessageFactory {

    private EmailMimeMessageFactory() {}

    static MimeMessage create(EmailMessage email, EmailProperties properties)
            throws MessagingException, java.io.UnsupportedEncodingException {
        return create(email, properties, new MimeMessage(Session.getInstance(new Properties())));
    }

    static MimeMessage create(EmailMessage email, EmailProperties properties, MimeMessage mimeMessage)
            throws MessagingException, java.io.UnsupportedEncodingException {
        EmailProperties.SenderProperties sender = properties.requireSender(email.source());
        boolean multipart = email.body().text() != null && email.body().html() != null;
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, multipart, StandardCharsets.UTF_8.name());

        helper.setTo(email.recipient());
        if (StringUtils.hasText(sender.getFromName())) {
            helper.setFrom(sender.getFrom(), sender.getFromName());
        } else {
            helper.setFrom(sender.getFrom());
        }
        if (StringUtils.hasText(sender.getReplyTo())) {
            helper.setReplyTo(sender.getReplyTo());
        }
        helper.setSubject(email.subject());

        if (email.body().text() != null && email.body().html() != null) {
            helper.setText(email.body().text(), email.body().html());
        } else if (email.body().html() != null) {
            helper.setText(email.body().html(), true);
        } else {
            helper.setText(email.body().text(), false);
        }

        return mimeMessage;
    }
}
