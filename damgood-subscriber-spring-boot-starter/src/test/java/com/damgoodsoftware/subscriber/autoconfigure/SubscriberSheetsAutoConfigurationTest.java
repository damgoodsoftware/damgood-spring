package com.damgoodsoftware.subscriber.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.damgoodsoftware.subscriber.SubscriberService;
import com.damgoodsoftware.subscriber.SubscriberStore;
import com.google.api.services.sheets.v4.Sheets;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class SubscriberSheetsAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    ConfigurationPropertiesAutoConfiguration.class,
                    SubscriberAutoConfiguration.class,
                    SubscriberSheetsAutoConfiguration.class));

    @Configuration(proxyBeanMethods = false)
    static class CustomPrefixConfiguration {

        @Bean
        @ConfigurationProperties("site.signup")
        SubscribersProperties customSubscribersProperties() {
            return new SubscribersProperties();
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class CustomStoreConfiguration {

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

    @Test
    void spreadsheetPropertiesAndSheetsBeanConfigureTheStoreFromCustomPrefix() {
        contextRunner
                .withUserConfiguration(CustomPrefixConfiguration.class)
                .withBean(Sheets.class, () -> mock(Sheets.class))
                .withPropertyValues("site.signup.sheets.spreadsheet-id=sheet-123")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(SubscriberService.class);
                    assertThat(context.getBean(SubscriberStoreFactory.class).isConfigured())
                            .isTrue();
                    assertThat(context.getBean(SubscriberStoreFactory.class).createStore())
                            .isInstanceOf(GoogleSheetsSubscriberStore.class);
                });
    }

    @Test
    void configuredSheetsWithoutClientFailsClearly() {
        contextRunner
                .withPropertyValues("damgood.subscribers.sheets.spreadsheet-id=sheet-123")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("no Sheets client bean is available");
                });
    }

    @Test
    void appDefinedStoreTakesPrecedenceOverConfiguredSheets() {
        contextRunner
                .withUserConfiguration(CustomStoreConfiguration.class)
                .withPropertyValues("damgood.subscribers.sheets.spreadsheet-id=sheet-123")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(SubscriberService.class);
                });
    }

    @Test
    void multipleConfiguredStoreFactoriesFailRatherThanChoosingOne() {
        contextRunner
                .withBean(
                        "firstStoreFactory",
                        SubscriberStoreFactory.class,
                        SubscriberSheetsAutoConfigurationTest::emptyFactory)
                .withBean(
                        "secondStoreFactory",
                        SubscriberStoreFactory.class,
                        SubscriberSheetsAutoConfigurationTest::emptyFactory)
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("multiple subscriber storage configurations are active");
                });
    }

    private static SubscriberStoreFactory emptyFactory() {
        return new SubscriberStoreFactory() {
            @Override
            public boolean isConfigured() {
                return true;
            }

            @Override
            public SubscriberStore createStore() {
                return new CustomStoreConfiguration().subscriberStore();
            }
        };
    }
}
