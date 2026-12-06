package com.damgoodsoftware.email.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.damgoodsoftware.email.EmailSender;
import com.damgoodsoftware.email.SimpleEmailSource;
import com.damgoodsoftware.email.sender.GmailApiEmailSender;
import com.damgoodsoftware.email.sender.JavaMailEmailSender;
import com.google.api.services.gmail.Gmail;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

class EmailSenderAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    ConfigurationPropertiesAutoConfiguration.class,
                    EmailPropertiesAutoConfiguration.class,
                    JavaMailEmailSenderAutoConfiguration.class,
                    GmailEmailSenderAutoConfiguration.class,
                    EmailTransportValidationAutoConfiguration.class));

    @Configuration(proxyBeanMethods = false)
    static class JavaMailConfiguration {

        @Bean
        JavaMailSender javaMailSender() {
            return mock(JavaMailSender.class);
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class GmailConfiguration {

        @Bean
        Gmail gmail() {
            return mock(Gmail.class);
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class CustomEmailSenderConfiguration {

        @Bean
        EmailSender customEmailSender() {
            return mock(EmailSender.class);
        }
    }

    @Test
    void createsSpringMailSenderWhenJavaMailSenderIsAvailable() {
        contextRunner.withUserConfiguration(JavaMailConfiguration.class).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(EmailSender.class);
            assertThat(context).hasSingleBean(JavaMailEmailSender.class);
        });
    }

    @Test
    void createsGmailSenderWhenGmailClientIsAvailable() {
        contextRunner.withUserConfiguration(GmailConfiguration.class).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(EmailSender.class);
            assertThat(context).hasSingleBean(GmailApiEmailSender.class);
        });
    }

    @Test
    void failsClearlyWhenBothBuiltInTransportsAreAvailable() {
        contextRunner
                .withUserConfiguration(JavaMailConfiguration.class, GmailConfiguration.class)
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasMessage(
                                    "Both JavaMailSender and Gmail clients are available for DamGood email. Configure only one transport or provide an EmailSender bean.");
                });
    }

    @Test
    void customEmailSenderTakesPrecedenceOverBuiltInTransports() {
        contextRunner
                .withUserConfiguration(
                        JavaMailConfiguration.class, GmailConfiguration.class, CustomEmailSenderConfiguration.class)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(EmailSender.class);
                    assertThat(context).hasBean("customEmailSender");
                });
    }

    @Test
    void canDisableEmailAutoConfiguration() {
        contextRunner
                .withUserConfiguration(JavaMailConfiguration.class)
                .withPropertyValues("damgood.email.enabled=false")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(EmailSender.class);
                });
    }

    @Test
    void bindsSenderProfilesAndDefaultsToEnabledWithNoProfiles() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();

            EmailProperties properties = context.getBean(EmailProperties.class);
            assertThat(properties.enabled()).isTrue();
            assertThat(properties.senders()).isEmpty();
        });

        contextRunner
                .withPropertyValues(
                        "damgood.email.senders.primary.from=sender@example.com",
                        "damgood.email.senders.primary.from-name=Example Sender",
                        "damgood.email.senders.primary.reply-to=replies@example.com")
                .run(context -> {
                    assertThat(context).hasNotFailed();

                    EmailProperties properties = context.getBean(EmailProperties.class);
                    assertThat(properties.senders())
                            .containsEntry(
                                    "primary",
                                    new EmailProperties.SenderProperties(
                                            "sender@example.com", "Example Sender", "replies@example.com"));
                    assertThat(properties
                                    .requireSender(SimpleEmailSource.of("primary"))
                                    .from())
                            .isEqualTo("sender@example.com");
                });
    }
}
