package com.damgoodsoftware.googleapis.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.google.auth.oauth2.GoogleCredentials;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class GoogleApisAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(GoogleApisAutoConfiguration.class));

    @Configuration(proxyBeanMethods = false)
    static class CustomCredentialsConfiguration {

        @Bean
        GoogleCredentials customGoogleCredentials() {
            return mock(GoogleCredentials.class);
        }
    }

    @Test
    void configuresLazyApplicationDefaultCredentials() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(GoogleCredentials.class);
            assertThat(context.getBeanFactory()
                            .getBeanDefinition("googleCredentials")
                            .isLazyInit())
                    .isTrue();
        });
    }

    @Test
    void defaultsApplicationNameToSpringApplicationName() {
        contextRunner
                .withPropertyValues("spring.application.name=test-application")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(GoogleApisProperties.class).applicationName())
                            .isEqualTo("test-application");
                });
    }

    @Test
    void defaultsApplicationNameWhenSpringApplicationNameIsMissing() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getBean(GoogleApisProperties.class).applicationName())
                    .isEqualTo("DamGood");
        });
    }

    @Test
    void allowsSharedApplicationNameOverride() {
        contextRunner
                .withPropertyValues("damgood.google.apis.application-name=shared-application")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(GoogleApisProperties.class).applicationName())
                            .isEqualTo("shared-application");
                });
    }

    @Test
    void backsOffWhenApplicationProvidesCredentials() {
        contextRunner
                .withUserConfiguration(CustomCredentialsConfiguration.class)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(GoogleCredentials.class);
                    assertThat(context.getBean(GoogleCredentials.class))
                            .isSameAs(context.getBean("customGoogleCredentials"));
                });
    }
}
