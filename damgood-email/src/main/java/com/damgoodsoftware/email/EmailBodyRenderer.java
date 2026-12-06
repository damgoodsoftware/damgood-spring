package com.damgoodsoftware.email;

/**
 * Renders an email template into its plain-text and/or HTML body.
 */
@FunctionalInterface
public interface EmailBodyRenderer {

    /**
     * Renders a template using the supplied locale and model variables.
     *
     * <p>The template name is logical: implementations apply their configured template prefix and
     * format-specific suffixes. The same context may be reused to render multiple template names.
     *
     * @param templateName the logical template name, without a prefix or suffix
     * @param context      the locale and model variables for rendering
     * @return the rendered email body
     * @throws RuntimeException if no supported template is available or rendering fails
     */
    EmailBody render(String templateName, EmailTemplateContext context);
}
