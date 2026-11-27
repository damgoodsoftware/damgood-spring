package com.damgoodsoftware.subscriber.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import com.damgoodsoftware.subscriber.SimpleSubscriberSource;
import com.damgoodsoftware.subscriber.Subscriber;
import com.damgoodsoftware.subscriber.SubscriberPolicy;
import com.damgoodsoftware.subscriber.SubscriberSource;
import com.damgoodsoftware.subscriber.SubscriberSourceCatalog;
import com.damgoodsoftware.subscriber.SubscriberStore;
import com.damgoodsoftware.subscriber.annotation.EnableSubscriberSources;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class SubscriberSourceRegistrationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    ConfigurationPropertiesAutoConfiguration.class,
                    SubscriberAutoConfiguration.class
            ));

    enum PageSource implements SubscriberSource {
        LANDING("landing-soon"),
        LAUNCH("launch-page");

        private final String slug;

        PageSource(String slug) {
            this.slug = slug;
        }

        @Override
        public String slug() {
            return slug;
        }
    }

    enum CampaignSource implements SubscriberSource {
        PARTNER("partner-campaign");

        private final String slug;

        CampaignSource(String slug) {
            this.slug = slug;
        }

        @Override
        public String slug() {
            return slug;
        }
    }

    static class DynamicSource implements SubscriberSource {

        @Override
        public String slug() {
            return "dynamic-source";
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableSubscriberSources(PageSource.class)
    static class EnumSourcesConfiguration {

        @Bean
        SubscriberStore subscriberStore() {
            return emptyStore();
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class CatalogConfiguration {

        @Bean
        SubscriberSourceCatalog campaignSources() {
            return () -> List.of(CampaignSource.PARTNER);
        }

        @Bean
        SubscriberStore subscriberStore() {
            return emptyStore();
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableSubscriberSources(DynamicSource.class)
    static class InvalidSourceConfiguration {}

    @Test
    void enableSubscriberSourcesRegistersEnumConstantsAndResolvesPropertiesToTypedSources() {
        contextRunner
                .withUserConfiguration(EnumSourcesConfiguration.class)
                .withPropertyValues("damgood.subscribers.enabled-sources=LANDING-SOON")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    SubscriberPolicy policy = context.getBean(SubscriberPolicy.class);

                    assertThat(policy.isSourceEnabled(PageSource.LANDING)).isTrue();
                    assertThat(policy.isSourceEnabled(PageSource.LAUNCH)).isFalse();
                    assertThat(policy.isSourceEnabled(SimpleSubscriberSource.of("other"))).isFalse();
                });
    }

    @Test
    void customCatalogBeansAreIncludedWhenResolvingConfiguredSources() {
        contextRunner
                .withUserConfiguration(CatalogConfiguration.class)
                .withPropertyValues("damgood.subscribers.enabled-sources=PARTNER-CAMPAIGN")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(SubscriberPolicy.class).isSourceEnabled(CampaignSource.PARTNER))
                            .isTrue();
                });
    }

    @Test
    void unknownConfiguredSourceFailsAtStartupWhenCatalogIsRegistered() {
        contextRunner
                .withUserConfiguration(EnumSourcesConfiguration.class)
                .withPropertyValues("damgood.subscribers.enabled-sources=not-registered")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("is not registered")
                            .hasStackTraceContaining("@EnableSubscriberSources");
                });
    }

    @Test
    void enableSubscriberSourcesRejectsNonEnumImplementations() {
        contextRunner
                .withUserConfiguration(InvalidSourceConfiguration.class)
                .withPropertyValues("damgood.subscribers.enabled=false")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("only accepts enum types");
                });
    }

    @Test
    void emptyEnabledSourcesStillAllowsAnyNonblankTypedSource() {
        contextRunner
                .withUserConfiguration(EnumSourcesConfiguration.class)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(SubscriberPolicy.class)
                            .isSourceEnabled(SimpleSubscriberSource.of("unlisted-source"))).isTrue();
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
}