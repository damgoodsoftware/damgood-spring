package com.damgoodsoftware.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class EmailMessageTest {

    @Test
    void acceptsPlainTextMessage() {
        var source = SimpleEmailSource.of("welcome");
        var body = new EmailBody("Thanks for signing up.", null);
        var message = new EmailMessage("traveler@example.com", "Welcome", body, source);

        assertThat(message.recipient()).isEqualTo("traveler@example.com");
        assertThat(message.body()).isEqualTo(body);
        assertThat(message.source()).isEqualTo(source);
    }

    @Test
    void acceptsHtmlMessageWithPlainTextAlternative() {
        var body = new EmailBody("Thanks!", "<p>Thanks!</p>");
        var message = new EmailMessage("traveler@example.com", "Welcome", body, SimpleEmailSource.of("welcome"));

        assertThat(message.body().text()).isEqualTo("Thanks!");
        assertThat(message.body().html()).isEqualTo("<p>Thanks!</p>");
    }

    @Test
    void requiresRecipientAndSubject() {
        assertThatIllegalArgumentException()
                .isThrownBy(() ->
                        new EmailMessage(" ", "Welcome", new EmailBody("Body", null), SimpleEmailSource.of("welcome")))
                .withMessage("recipient must not be blank");
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new EmailMessage(
                        "traveler@example.com", "", new EmailBody("Body", null), SimpleEmailSource.of("welcome")))
                .withMessage("subject must not be blank");
    }

    @Test
    void requiresBodyAndSource() {
        assertThatIllegalArgumentException()
                .isThrownBy(() ->
                        new EmailMessage("traveler@example.com", "Welcome", null, SimpleEmailSource.of("welcome")))
                .withMessage("body must not be null");
        assertThatIllegalArgumentException()
                .isThrownBy(
                        () -> new EmailMessage("traveler@example.com", "Welcome", new EmailBody("Body", null), null))
                .withMessage("source must not be null");
    }
}
