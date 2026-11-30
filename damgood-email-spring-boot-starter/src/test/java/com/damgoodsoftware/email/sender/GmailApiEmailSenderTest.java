package com.damgoodsoftware.email.sender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.damgoodsoftware.email.EmailBody;
import com.damgoodsoftware.email.EmailMessage;
import com.damgoodsoftware.email.SimpleEmailSource;
import com.damgoodsoftware.email.autoconfigure.EmailProperties;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.Message;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class GmailApiEmailSenderTest {

    @Test
    void encodesMimeMessageAndSendsThroughMeEndpoint() throws Exception {
        Gmail gmail = mock(Gmail.class);
        Gmail.Users users = mock(Gmail.Users.class);
        Gmail.Users.Messages messages = mock(Gmail.Users.Messages.class);
        Gmail.Users.Messages.Send send = mock(Gmail.Users.Messages.Send.class);
        when(gmail.users()).thenReturn(users);
        when(users.messages()).thenReturn(messages);
        when(messages.send(eq("me"), any(Message.class))).thenReturn(send);
        when(send.execute()).thenReturn(new Message());

        GmailApiEmailSender sender = new GmailApiEmailSender(gmail, emailProperties());
        sender.send(new EmailMessage(
                "traveler@example.com",
                "Welcome aboard",
                new EmailBody("Plain welcome", "<p>HTML welcome</p>"),
                SimpleEmailSource.of("welcome")));

        var messageCaptor = org.mockito.ArgumentCaptor.forClass(Message.class);
        verify(messages).send(eq("me"), messageCaptor.capture());
        String mime = new String(
                Base64.getUrlDecoder().decode(messageCaptor.getValue().getRaw()), StandardCharsets.UTF_8);
        assertThat(mime).contains("To: traveler@example.com");
        assertThat(mime).contains("From: Not So Jet Set <welcome@example.com>");
        assertThat(mime).contains("Subject: Welcome aboard");
        assertThat(mime).contains("Plain welcome");
        assertThat(mime).contains("<p>HTML welcome</p>");
    }

    private EmailProperties emailProperties() {
        EmailProperties properties = new EmailProperties();
        EmailProperties.SenderProperties welcome = new EmailProperties.SenderProperties();
        welcome.setFrom("welcome@example.com");
        welcome.setFromName("Not So Jet Set");
        properties.getSenders().put("welcome", welcome);
        return properties;
    }
}
