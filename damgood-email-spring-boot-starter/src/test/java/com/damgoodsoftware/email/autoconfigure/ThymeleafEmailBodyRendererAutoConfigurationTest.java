package com.damgoodsoftware.email.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.damgoodsoftware.email.EmailBody;
import com.damgoodsoftware.email.EmailBodyRenderer;
import com.damgoodsoftware.email.EmailTemplateContext;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.autoconfigure.context.MessageSourceAutoConfiguration;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class ThymeleafEmailBodyRendererAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    ConfigurationPropertiesAutoConfiguration.class,
                    MessageSourceAutoConfiguration.class,
                    ThymeleafEmailBodyRendererAutoConfiguration.class))
            .withPropertyValues("spring.messages.basename=email/test-messages");

    @Configuration(proxyBeanMethods = false)
    static class CustomRendererConfiguration {

        @Bean
        EmailBodyRenderer customEmailBodyRenderer() {
            return (templateName, context) -> new EmailBody("Custom renderer", null);
        }
    }

    @Test
    void createsRendererByDefaultWithTheEmailTemplatePrefix() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(EmailBodyRenderer.class);

            EmailTemplatesProperties properties = context.getBean(EmailTemplatesProperties.class);
            assertThat(properties.enabled()).isTrue();
            assertThat(properties.thymeleaf().enabled()).isTrue();
            assertThat(properties.thymeleaf().prefix()).isEqualTo("classpath:/templates/email/");
        });
    }

    @Test
    void doesNotCreateRendererWhenTemplatesAreDisabled() {
        contextRunner
                .withPropertyValues("damgood.email.templates.enabled=false")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(EmailBodyRenderer.class);
                });
    }

    @Test
    void doesNotCreateRendererWhenThymeleafIsDisabled() {
        contextRunner
                .withPropertyValues("damgood.email.templates.thymeleaf.enabled=false")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(EmailBodyRenderer.class);
                });
    }

    @Test
    void doesNotRequireThymeleafWhenItIsAbsentFromTheClasspath() {
        contextRunner.withClassLoader(new FilteredClassLoader("org.thymeleaf")).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(EmailBodyRenderer.class);
        });
    }

    @Test
    void applicationRendererTakesPrecedence() {
        contextRunner.withUserConfiguration(CustomRendererConfiguration.class).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(EmailBodyRenderer.class);
            assertThat(context.getBean(EmailBodyRenderer.class)
                            .render("ignored", new EmailTemplateContext(Locale.US, Map.of())))
                    .isEqualTo(new EmailBody("Custom renderer", null));
        });
    }

    @Test
    void rendersWithCustomPrefixAndResolvesMessagesUsingContextLocale() {
        contextRunner
                .withPropertyValues(
                        "damgood.email.templates.thymeleaf.prefix=classpath:/custom-email/",
                        "spring.messages.basename=email/test-messages")
                .run(context -> {
                    assertThat(context).hasNotFailed();

                    EmailBodyRenderer renderer = context.getBean(EmailBodyRenderer.class);
                    EmailBody body = renderer.render(
                            "localized", new EmailTemplateContext(Locale.FRENCH, Map.of("traveler", "Avery")));

                    assertThat(body.html()).contains("Bonjour, Avery!");
                    assertThat(body.text()).contains("Bonjour, Avery!");
                });
    }

    @Test
    void supportsHtmlOnlyAndTextOnlyTemplatesAndFailsWhenBothAreMissing() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();

            EmailBodyRenderer renderer = context.getBean(EmailBodyRenderer.class);
            EmailTemplateContext templateContext = new EmailTemplateContext(Locale.US, Map.of("value", "rendered"));

            EmailBody htmlOnly = renderer.render("renderer/html-only", templateContext);
            assertThat(htmlOnly.html()).contains("HTML only:", ">rendered<");
            assertThat(htmlOnly.text()).isNull();

            EmailBody textOnly = renderer.render("renderer/text-only", templateContext);
            assertThat(textOnly.text()).contains("TEXT only: rendered");
            assertThat(textOnly.html()).isNull();

            assertThatThrownBy(() -> renderer.render("renderer/missing", templateContext))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("renderer/missing");
        });
    }
}
