package com.damgoodsoftware.subscriber.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.damgoodsoftware.subscriber.Subscriber;
import com.damgoodsoftware.subscriber.SubscriberService;
import com.damgoodsoftware.subscriber.SubscriberSource;
import com.damgoodsoftware.subscriber.SubscriberStore;
import com.google.api.services.sheets.v4.Sheets;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@ExtendWith(OutputCaptureExtension.class)
class SubscriberInMemoryAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    ConfigurationPropertiesAutoConfiguration.class,
                    SubscriberAutoConfiguration.class,
                    SubscriberSheetsAutoConfiguration.class,
                    SubscriberInMemoryAutoConfiguration.class));

    @Configuration(proxyBeanMethods = false)
    static class CustomStoreConfiguration {

        @Bean
        SubscriberStore subscriberStore() {
            return emptyStore();
        }
    }

    @Test
    void explicitInMemoryStoreStartsWithTestingOnlyWarning(CapturedOutput output) {
        contextRunner
                .withPropertyValues("damgood.subscribers.in-memory.enabled=true")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(SubscriberService.class);
                    assertThat(context.getBean("inMemorySubscriberStoreFactory", SubscriberStoreFactory.class)
                                    .isConfigured())
                            .isTrue();
                });

        assertThat(output)
                .contains("In-memory subscriber storage is enabled")
                .contains("local development and testing only")
                .contains("not shared across instances");
    }

    @Test
    void inMemoryStoreChecksEmailsCaseInsensitively() {
        InMemorySubscriberStore store = new InMemorySubscriberStore();
        Subscriber subscriber = new Subscriber("Person@Example.com", new TestSource(), Instant.EPOCH);

        store.save(subscriber);

        assertThat(store.existsByEmail("person@example.com")).isTrue();
        assertThat(store.existsByEmail("other@example.com")).isFalse();
    }

    @Test
    void inMemoryAndSheetsConfigurationsConflict() {
        contextRunner
                .withBean(Sheets.class, () -> mock(Sheets.class))
                .withPropertyValues(
                        "damgood.subscribers.in-memory.enabled=true",
                        "damgood.subscribers.sheets.spreadsheet-id=sheet-123")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("multiple subscriber storage configurations are active");
                });
    }

    @Test
    void applicationStoreTakesPrecedenceOverExplicitInMemoryConfiguration() {
        contextRunner
                .withUserConfiguration(CustomStoreConfiguration.class)
                .withPropertyValues("damgood.subscribers.in-memory.enabled=true")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(SubscriberService.class);
                });
    }

    private static SubscriberStore emptyStore() {
        return new SubscriberStore() {
            @Override
            public boolean existsByEmail(String email) {
                return false;
            }

            @Override
            public void save(Subscriber subscriber) {}
        };
    }

    private static class TestSource implements SubscriberSource {

        @Override
        public String slug() {
            return "test";
        }
    }
}
