package com.damgoodsoftware.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class EmailMessageTest {

    @Test
    void acceptsPlainTextMessage() {
        var source = SimpleEmailSource.of("primary");
        var body = new EmailBody("Plain content", null);
        var message = new EmailMessage("recipient@example.com", "Test message", body, source);

        assertThat(message.recipient()).isEqualTo("recipient@example.com");
        assertThat(message.body()).isEqualTo(body);
        assertThat(message.source()).isEqualTo(source);
    }

    @Test
    void acceptsHtmlMessageWithPlainTextAlternative() {
        var body = new EmailBody("Plain content", "<p>HTML content</p>");
        var message = new EmailMessage("recipient@example.com", "Test message", body, SimpleEmailSource.of("primary"));

        assertThat(message.body().text()).isEqualTo("Plain content");
        assertThat(message.body().html()).isEqualTo("<p>HTML content</p>");
    }

    @Test
    void requiresRecipientAndSubject() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new EmailMessage(
                        " ", "Test message", new EmailBody("Body", null), SimpleEmailSource.of("primary")))
                .withMessage("recipient must not be blank");
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new EmailMessage(
                        "recipient@example.com", "", new EmailBody("Body", null), SimpleEmailSource.of("primary")))
                .withMessage("subject must not be blank");
    }

    @Test
    void requiresBodyAndSource() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new EmailMessage(
                        "recipient@example.com", "Test message", null, SimpleEmailSource.of("primary")))
                .withMessage("body must not be null");
        assertThatIllegalArgumentException()
                .isThrownBy(() ->
                        new EmailMessage("recipient@example.com", "Test message", new EmailBody("Body", null), null))
                .withMessage("source must not be null");
    }
}
