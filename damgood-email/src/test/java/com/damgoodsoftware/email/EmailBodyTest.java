package com.damgoodsoftware.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class EmailBodyTest {

    @Test
    void acceptsTextOnlyBody() {
        var body = new EmailBody("Plain text", null);

        assertThat(body.text()).isEqualTo("Plain text");
        assertThat(body.html()).isNull();
    }

    @Test
    void acceptsHtmlOnlyBody() {
        var body = new EmailBody(null, "<p>HTML</p>");

        assertThat(body.text()).isNull();
        assertThat(body.html()).isEqualTo("<p>HTML</p>");
    }

    @Test
    void requiresAtLeastOneNonblankRepresentation() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new EmailBody(" ", null))
                .withMessage("at least one of text or html must not be blank");
    }
}
