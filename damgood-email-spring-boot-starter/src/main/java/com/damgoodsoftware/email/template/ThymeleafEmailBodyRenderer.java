package com.damgoodsoftware.email.template;

import com.damgoodsoftware.email.EmailBody;
import com.damgoodsoftware.email.EmailBodyRenderer;
import com.damgoodsoftware.email.EmailTemplateContext;
import java.util.Objects;
import org.springframework.context.ApplicationContext;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

/**
 * Thymeleaf-backed renderer for email HTML and plain-text templates.
 */
public class ThymeleafEmailBodyRenderer implements EmailBodyRenderer {

    private final SpringTemplateEngine htmlTemplateEngine;
    private final SpringTemplateEngine textTemplateEngine;
    private final ApplicationContext applicationContext;
    private final String prefix;

    public ThymeleafEmailBodyRenderer(
            SpringTemplateEngine htmlTemplateEngine,
            SpringTemplateEngine textTemplateEngine,
            ApplicationContext applicationContext,
            String prefix) {
        this.htmlTemplateEngine = Objects.requireNonNull(htmlTemplateEngine, "htmlTemplateEngine must not be null");
        this.textTemplateEngine = Objects.requireNonNull(textTemplateEngine, "textTemplateEngine must not be null");
        this.applicationContext = Objects.requireNonNull(applicationContext, "applicationContext must not be null");
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException("Email template prefix must not be blank");
        }
        this.prefix = prefix.endsWith("/") ? prefix : prefix + "/";
    }

    @Override
    public EmailBody render(String templateName, EmailTemplateContext templateContext) {
        Objects.requireNonNull(templateName, "templateName must not be null");
        Objects.requireNonNull(templateContext, "templateContext must not be null");

        boolean hasTextTemplate = templateExists(templateName, ".txt");
        boolean hasHtmlTemplate = templateExists(templateName, ".html");
        if (!hasTextTemplate && !hasHtmlTemplate) {
            throw new IllegalStateException("No HTML or text email template found for '" + templateName + "'");
        }

        Context context = new Context(templateContext.locale());
        templateContext.variables().forEach(context::setVariable);

        String text = hasTextTemplate ? textTemplateEngine.process(templateName, context) : null;
        String html = hasHtmlTemplate ? htmlTemplateEngine.process(templateName, context) : null;
        return new EmailBody(text, html);
    }

    private boolean templateExists(String templateName, String suffix) {
        return applicationContext.getResource(prefix + templateName + suffix).exists();
    }
}
