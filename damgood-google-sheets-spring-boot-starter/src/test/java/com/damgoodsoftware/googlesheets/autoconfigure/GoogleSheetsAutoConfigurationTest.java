package com.damgoodsoftware.googlesheets.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.google.api.services.sheets.v4.Sheets;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class GoogleSheetsAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    ConfigurationPropertiesAutoConfiguration.class,
                    GoogleSheetsAutoConfiguration.class
            ));

    @Configuration(proxyBeanMethods = false)
    static class TestCredentialsConfiguration {

        @Bean
        GoogleCredentials googleCredentials() {
            return GoogleCredentials.create(new AccessToken(
                    "test-token",
                    Date.from(Instant.now().plusSeconds(3600))
            ));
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
    void createsSheetsClientUsingProvidedCredentials() {
        contextRunner
                .withUserConfiguration(TestCredentialsConfiguration.class)
                .withPropertyValues(
                        "spring.application.name=test-application",
                        "damgood.google.sheets.application-name=custom-application"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(Sheets.class);
                    assertThat(context.getBean(GoogleSheetsProperties.class).getApplicationName())
                            .isEqualTo("custom-application");
                });
    }

    @Test
    void backsOffWhenApplicationProvidesSheetsClient() {
        contextRunner
                .withUserConfiguration(CustomSheetsConfiguration.class)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(Sheets.class);
                    assertThat(context.getBean(Sheets.class))
                            .isSameAs(context.getBean("customSheetsClient"));
                });
    }

    @Test
    void canDisableAutoConfiguration() {
        contextRunner
                .withPropertyValues("damgood.google.sheets.enabled=false")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(Sheets.class);
                });
    }

    @Test
    void defaultClientIsLazyUntilRequested() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getBeanFactory().getBeanDefinition("googleSheetsClient").isLazyInit())
                    .isTrue();
        });
    }
}