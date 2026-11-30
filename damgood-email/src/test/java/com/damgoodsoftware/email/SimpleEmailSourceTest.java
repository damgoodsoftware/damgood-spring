package com.damgoodsoftware.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class SimpleEmailSourceTest {

    @Test
    void trimsAndLowercasesSlug() {
        assertThat(SimpleEmailSource.of(" Welcome-Email ").slug()).isEqualTo("welcome-email");
    }

    @Test
    void requiresNonblankSlug() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> SimpleEmailSource.of(" "))
                .withMessage("EmailSource slug must not be null or blank");
    }
}
