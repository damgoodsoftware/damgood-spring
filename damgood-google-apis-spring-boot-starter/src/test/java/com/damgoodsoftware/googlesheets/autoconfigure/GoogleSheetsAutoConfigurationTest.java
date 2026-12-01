package com.damgoodsoftware.googlesheets.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.damgoodsoftware.googleapis.autoconfigure.GoogleApisAutoConfiguration;
import com.google.api.services.sheets.v4.Sheets;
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

class GoogleSheetsAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    ConfigurationPropertiesAutoConfiguration.class,
                    GoogleApisAutoConfiguration.class,
                    GoogleSheetsAutoConfiguration.class));

    @Configuration(proxyBeanMethods = false)
    static class TestCredentialsConfiguration {

        @Bean
        GoogleCredentials googleCredentials() {
            return GoogleCredentials.create(
                    new AccessToken("test-token", Date.from(Instant.now().plusSeconds(3600))));
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class CustomSheetsConfiguration {

        @Bean
        Sheets customSheetsClient() {
            return mock(Sheets.class);
        }
    }

    @Test
    void createsSheetsClientUsingGoogleCredentials() {
        contextRunner.withUserConfiguration(TestCredentialsConfiguration.class).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(Sheets.class);
            assertThat(context.getBean(Sheets.class)).isNotNull();
        });
    }

    @Test
    void inheritsSharedApplicationNameFromSpringApplicationName() {
        contextRunner
                .withUserConfiguration(TestCredentialsConfiguration.class)
                .withPropertyValues("spring.application.name=test-application")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(GoogleSheetsSettings.class).applicationName())
                            .isEqualTo("test-application");
                    assertThat(context.getBean(Sheets.class).getApplicationName())
                            .isEqualTo("test-application");
                });
    }

    @Test
    void allowsApplicationNameOverride() {
        contextRunner
                .withUserConfiguration(TestCredentialsConfiguration.class)
                .withPropertyValues("damgood.google.sheets.application-name=custom-application")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(GoogleSheetsSettings.class).applicationName())
                            .isEqualTo("custom-application");
                    assertThat(context.getBean(Sheets.class).getApplicationName())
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
                    assertThat(context.getBean(GoogleSheetsSettings.class).applicationName())
                            .isEqualTo("shared-application");
                    assertThat(context.getBean(Sheets.class).getApplicationName())
                            .isEqualTo("shared-application");
                });
    }

    @Test
    void defaultsApplicationNameWhenSpringApplicationNameIsMissing() {
        contextRunner.withUserConfiguration(TestCredentialsConfiguration.class).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getBean(GoogleSheetsSettings.class).applicationName())
                    .isEqualTo("DamGood");
            assertThat(context.getBean(Sheets.class).getApplicationName()).isEqualTo("DamGood");
        });
    }

    @Test
    void backsOffWhenApplicationProvidesSheetsClient() {
        contextRunner.withUserConfiguration(CustomSheetsConfiguration.class).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(Sheets.class);
            assertThat(context.getBean(Sheets.class)).isSameAs(context.getBean("customSheetsClient"));
        });
    }

    @Test
    void canDisableAutoConfiguration() {
        contextRunner.withPropertyValues("damgood.google.sheets.enabled=false").run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(Sheets.class);
        });
    }

    @Test
    void doesNotConfigureWhenSheetsClientIsNotOnClasspath() {
        contextRunner.withClassLoader(new FilteredClassLoader(Sheets.class)).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(Sheets.class);
            assertThat(context).doesNotHaveBean(GoogleSheetsProperties.class);
        });
    }

    @Test
    void defaultClientIsLazyUntilRequested() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getBeanFactory()
                            .getBeanDefinition("googleSheetsClient")
                            .isLazyInit())
                    .isTrue();
        });
    }
}
