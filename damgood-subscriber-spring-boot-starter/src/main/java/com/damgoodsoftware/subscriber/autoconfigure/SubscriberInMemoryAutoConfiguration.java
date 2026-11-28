package com.damgoodsoftware.subscriber.autoconfigure;

import com.damgoodsoftware.subscriber.SubscriberStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Provides the in-memory subscriber-store candidate when explicitly enabled.
 */
@AutoConfiguration(after = SubscriberAutoConfiguration.class)
public class SubscriberInMemoryAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(SubscriberInMemoryAutoConfiguration.class);

    @Bean
    SubscriberStoreFactory inMemorySubscriberStoreFactory(SubscribersProperties properties) {
        return new SubscriberStoreFactory() {
            @Override
            public boolean isConfigured() {
                return properties.isEnabled() && properties.getInMemory().isEnabled();
            }

            @Override
            public SubscriberStore createStore() {
                log.warn(
                        "In-memory subscriber storage is enabled. It is intended for local development and testing "
                                + "only; subscriber data is lost when the application stops and is not shared across instances.");
                return new InMemorySubscriberStore();
            }
        };
    }
}
