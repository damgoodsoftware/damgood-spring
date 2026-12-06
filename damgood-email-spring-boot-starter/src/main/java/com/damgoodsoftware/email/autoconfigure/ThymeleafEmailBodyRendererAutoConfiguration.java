package com.damgoodsoftware.email.autoconfigure;

import com.damgoodsoftware.email.EmailBodyRenderer;
import com.damgoodsoftware.email.template.ThymeleafEmailBodyRenderer;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.templatemode.TemplateMode;

@AutoConfiguration(afterName = "org.springframework.boot.autoconfigure.context.MessageSourceAutoConfiguration")
@ConditionalOnClass(name = "org.thymeleaf.spring6.SpringTemplateEngine")
@ConditionalOnProperty(
        prefix = "damgood.email.templates",
        name = {"enabled", "thymeleaf.enabled"},
        havingValue = "true",
        matchIfMissing = true)
@ConditionalOnMissingBean(EmailBodyRenderer.class)
@EnableConfigurationProperties(EmailTemplatesProperties.class)
public class ThymeleafEmailBodyRendererAutoConfiguration {

    @Bean
    EmailBodyRenderer thymeleafEmailBodyRenderer(
            ApplicationContext applicationContext, MessageSource messageSource, EmailTemplatesProperties properties) {
        String prefix = properties.thymeleaf().prefix();
        SpringTemplateEngine htmlTemplateEngine =
                createTemplateEngine(applicationContext, messageSource, properties, ".html", TemplateMode.HTML);
        SpringTemplateEngine textTemplateEngine =
                createTemplateEngine(applicationContext, messageSource, properties, ".txt", TemplateMode.TEXT);
        return new ThymeleafEmailBodyRenderer(htmlTemplateEngine, textTemplateEngine, applicationContext, prefix);
    }

    private static SpringTemplateEngine createTemplateEngine(
            ApplicationContext applicationContext,
            MessageSource messageSource,
            EmailTemplatesProperties properties,
            String suffix,
            TemplateMode templateMode) {
        SpringResourceTemplateResolver resolver = new SpringResourceTemplateResolver();
        resolver.setApplicationContext(applicationContext);
        resolver.setPrefix(properties.thymeleaf().prefix());
        resolver.setSuffix(suffix);
        resolver.setTemplateMode(templateMode);
        resolver.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resolver.setCheckExistence(true);

        SpringTemplateEngine templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(resolver);
        templateEngine.setTemplateEngineMessageSource(messageSource);
        return templateEngine;
    }
}
