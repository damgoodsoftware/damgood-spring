package com.damgoodsoftware.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

class EmailTemplateContextTest {

    @Test
    void storesLocaleAndAnImmutableSnapshotOfVariables() {
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", "Traveler");

        EmailTemplateContext context = new EmailTemplateContext(Locale.US, variables);
        variables.put("name", "Changed");

        assertThat(context.locale()).isEqualTo(Locale.US);
        assertThat(context.variables().get("name")).isEqualTo("Traveler");
        assertThatThrownBy(() -> context.variables().clear()).isInstanceOf(UnsupportedOperationException.class);
    }
}
