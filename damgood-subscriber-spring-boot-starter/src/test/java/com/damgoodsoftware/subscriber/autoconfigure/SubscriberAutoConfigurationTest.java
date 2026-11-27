package com.damgoodsoftware.subscriber.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import com.damgoodsoftware.subscriber.SubscriberPolicy;
import com.damgoodsoftware.subscriber.SubscriberService;
import com.damgoodsoftware.subscriber.SubscriberStore;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class SubscriberAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    ConfigurationPropertiesAutoConfiguration.class,
                    SubscriberAutoConfiguration.class
            ));

    @Configuration(proxyBeanMethods = false)
    static class TestStoreConfiguration {

        @Bean
        SubscriberStore subscriberStore() {
            return new SubscriberStore() {
                @Override
                public boolean existsByEmail(String email) {
                    return false;
                }

                @Override
                public void save(com.damgoodsoftware.subscriber.Subscriber subscriber) {}
            };
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class CustomPrefixConfiguration {

        @Bean
        @ConfigurationProperties("site.signup")
        SubscribersProperties customSubscribersProperties() {
            return new SubscribersProperties();
        }
    }

    @Test
    void defaultConfigurationBindsPropertiesAndCreatesServiceWithStore() {
        contextRunner
                .withUserConfiguration(TestStoreConfiguration.class)
                .withPropertyValues(
                        "damgood.subscribers.enabled=false",
                        "damgood.subscribers.enabled-sources=landing-soon"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(SubscriberService.class);
                    assertThat(context).hasSingleBean(Clock.class);
                    var policy = context.getBean(SubscriberPolicy.class);
                    assertThat(policy.enabled()).isFalse();
                    assertThat(policy.isSourceEnabled("LANDING-SOON")).isFalse();
                });
    }

    @Test
    void missingStoreFailsWhenSignupsAreEnabled() {
        contextRunner.run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure())
                    .hasStackTraceContaining("no SubscriberStore is configured");
        });
    }

    @Test
    void disabledSignupsDoNotRequireStore() {
        contextRunner
                .withPropertyValues("damgood.subscribers.enabled=false")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(SubscriberService.class);
                });
    }

    @Test
    void customPropertiesBeanReplacesDefaultPrefixBinding() {
        contextRunner
                .withUserConfiguration(CustomPrefixConfiguration.class, TestStoreConfiguration.class)
                .withPropertyValues(
                        "site.signup.enabled=true",
                        "site.signup.enabled-sources=custom-source",
                        "damgood.subscribers.enabled=false"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    var policy = context.getBean(SubscriberPolicy.class);
                    assertThat(policy.enabled()).isTrue();
                    assertThat(policy.isSourceEnabled("custom-source")).isTrue();
                    assertThat(policy.isSourceEnabled("other-source")).isFalse();
                });
    }

    @Test
    void multipleStoresFailWhenSignupsAreEnabled() {
        contextRunner
                .withBean("firstSubscriberStore", SubscriberStore.class, () -> emptyStore())
                .withBean("secondSubscriberStore", SubscriberStore.class, () -> emptyStore())
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("multiple SubscriberStore beans are configured");
                });
    }

    private static SubscriberStore emptyStore() {
        return new SubscriberStore() {
            @Override
            public boolean existsByEmail(String email) {
                return false;
            }

            @Override
            public void save(com.damgoodsoftware.subscriber.Subscriber subscriber) {}
        };
    }
}