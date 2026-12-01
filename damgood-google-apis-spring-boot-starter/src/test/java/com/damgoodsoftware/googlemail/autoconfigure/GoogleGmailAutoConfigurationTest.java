package com.damgoodsoftware.googlemail.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.damgoodsoftware.googleapis.autoconfigure.GoogleApisAutoConfiguration;
import com.google.api.services.gmail.Gmail;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class GoogleGmailAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    ConfigurationPropertiesAutoConfiguration.class,
                    GoogleApisAutoConfiguration.class,
                    GoogleGmailAutoConfiguration.class));

    @Configuration(proxyBeanMethods = false)
    static class TestCredentialsConfiguration {

        @Bean
        GoogleCredentials googleCredentials() {
            return GoogleCredentials.create(
                    new AccessToken("test-token", Date.from(Instant.now().plusSeconds(3600))));
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class CustomGmailConfiguration {

        @Bean
        Gmail customGmailClient() {
            return mock(Gmail.class);
        }
    }

    @Test
    void createsGmailClientUsingGoogleCredentials() {
        contextRunner.withUserConfiguration(TestCredentialsConfiguration.class).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(Gmail.class);
            assertThat(context.getBean(Gmail.class)).isNotNull();
        });
    }

    @Test
    void inheritsSharedApplicationNameFromSpringApplicationName() {
        contextRunner
                .withUserConfiguration(TestCredentialsConfiguration.class)
                .withPropertyValues("spring.application.name=test-application")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(GoogleGmailSettings.class).applicationName())
                            .isEqualTo("test-application");
                    assertThat(context.getBean(Gmail.class).getApplicationName())
                            .isEqualTo("test-application");
                });
    }

    @Test
    void allowsApplicationNameOverride() {
        contextRunner
                .withUserConfiguration(TestCredentialsConfiguration.class)
                .withPropertyValues("damgood.google.gmail.application-name=custom-application")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(GoogleGmailSettings.class).applicationName())
                            .isEqualTo("custom-application");
                    assertThat(context.getBean(Gmail.class).getApplicationName())
                            .isEqualTo("custom-application");
                });
    }

    @Test
    void inheritsSharedApplicationNameOverride() {
        contextRunner
                .withUserConfiguration(TestCredentialsConfiguration.class)
                .withPropertyValues("damgood.google.apis.application-name=shared-application")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(GoogleGmailSettings.class).applicationName())
                            .isEqualTo("shared-application");
                    assertThat(context.getBean(Gmail.class).getApplicationName())
                            .isEqualTo("shared-application");
                });
    }

    @Test
    void defaultsApplicationNameWhenSpringApplicationNameIsMissing() {
        contextRunner.withUserConfiguration(TestCredentialsConfiguration.class).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getBean(GoogleGmailSettings.class).applicationName())
                    .isEqualTo("DamGood");
            assertThat(context.getBean(Gmail.class).getApplicationName()).isEqualTo("DamGood");
        });
    }

    @Test
    void backsOffWhenApplicationProvidesGmailClient() {
        contextRunner.withUserConfiguration(CustomGmailConfiguration.class).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(Gmail.class);
            assertThat(context.getBean(Gmail.class)).isSameAs(context.getBean("customGmailClient"));
        });
    }

    @Test
    void canDisableAutoConfiguration() {
        contextRunner.withPropertyValues("damgood.google.gmail.enabled=false").run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(Gmail.class);
        });
    }

    @Test
    void doesNotConfigureWhenGmailClientIsNotOnClasspath() {
        contextRunner.withClassLoader(new FilteredClassLoader(Gmail.class)).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(Gmail.class);
            assertThat(context).doesNotHaveBean(GoogleGmailProperties.class);
        });
    }

    @Test
    void defaultClientIsLazyUntilRequested() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getBeanFactory()
                            .getBeanDefinition("googleGmailClient")
                            .isLazyInit())
                    .isTrue();
        });
    }
}
