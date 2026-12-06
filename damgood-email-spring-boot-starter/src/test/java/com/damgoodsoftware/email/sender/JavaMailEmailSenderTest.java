package com.damgoodsoftware.email.sender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.damgoodsoftware.email.EmailBody;
import com.damgoodsoftware.email.EmailMessage;
import com.damgoodsoftware.email.EmailSendingException;
import com.damgoodsoftware.email.SimpleEmailSource;
import com.damgoodsoftware.email.autoconfigure.EmailProperties;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;

class JavaMailEmailSenderTest {

    @Test
    void buildsMessageUsingConfiguredSenderIdentity() throws Exception {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        EmailProperties properties = emailProperties();
        JavaMailEmailSender sender = new JavaMailEmailSender(mailSender, properties);

        sender.send(new EmailMessage(
                "recipient@example.com",
                "Test message",
                new EmailBody("Plain content", "<p>HTML content</p>"),
                SimpleEmailSource.of("primary")));

        mimeMessage.saveChanges();
        verify(mailSender).send(mimeMessage);
        assertThat(mimeMessage.getFrom()[0].toString()).contains("Example Sender");
        assertThat(mimeMessage.getFrom()[0].toString()).contains("sender@example.com");
        assertThat(mimeMessage.getRecipients(MimeMessage.RecipientType.TO)[0].toString())
                .isEqualTo("recipient@example.com");
        assertThat(mimeMessage.getReplyTo()[0].toString()).isEqualTo("replies@example.com");
        assertThat(mimeMessage.getSubject()).isEqualTo("Test message");
        assertThat(mimeMessage.getContentType()).contains("multipart/");
    }

    @Test
    void rejectsUnconfiguredEmailSource() {
        JavaMailEmailSender sender =
                new JavaMailEmailSender(mock(JavaMailSender.class), new EmailProperties(true, Map.of()));

        assertThatThrownBy(() -> sender.send(new EmailMessage(
                        "traveler@example.com",
                        "Welcome",
                        new EmailBody("Plain welcome", null),
                        SimpleEmailSource.of("unknown"))))
                .isInstanceOf(EmailSendingException.class)
                .hasMessage("No From address is configured for email source 'unknown'");
    }

    private EmailProperties emailProperties() {
        return new EmailProperties(
                true,
                Map.of(
                        "primary",
                        new EmailProperties.SenderProperties(
                                "sender@example.com", "Example Sender", "replies@example.com")));
    }
}
