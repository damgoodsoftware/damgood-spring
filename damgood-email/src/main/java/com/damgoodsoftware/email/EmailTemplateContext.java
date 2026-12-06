package com.damgoodsoftware.email;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Locale and model variables supplied when rendering an email template.
 *
 * @param locale    the locale used to resolve localized template messages
 * @param variables values made available to the template
 */
public record EmailTemplateContext(Locale locale, Map<String, ?> variables) {

    public EmailTemplateContext {
        Objects.requireNonNull(locale, "locale must not be null");
        variables = Map.copyOf(Objects.requireNonNull(variables, "variables must not be null"));
    }
}
