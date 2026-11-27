package com.damgoodsoftware.subscriber.autoconfigure;

import com.damgoodsoftware.subscriber.SimpleSubscriberSource;
import com.damgoodsoftware.subscriber.SubscriberPolicy;
import com.damgoodsoftware.subscriber.SubscriberSource;
import com.damgoodsoftware.subscriber.SubscriberSourceCatalog;
import com.damgoodsoftware.subscriber.SubscriberService;
import com.damgoodsoftware.subscriber.SubscriberStore;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;

/**
 * Spring Boot auto-configuration for subscriber properties and service.
 */
@AutoConfiguration
public class SubscriberAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(SubscribersProperties.class)
    @ConfigurationProperties(prefix = "damgood.subscribers")
    public SubscribersProperties subscribersProperties() {
        return new SubscribersProperties();
    }

    @Bean
    @ConditionalOnMissingBean
    public SubscriberPolicy subscriberPolicy(
            SubscribersProperties properties,
            ObjectProvider<SubscriberSourceCatalog> sourceCatalogProvider
    ) {
        List<SubscriberSourceCatalog> catalogs = sourceCatalogProvider.orderedStream().toList();
        Collection<SubscriberSource> enabledSources = resolveEnabledSources(properties.getEnabledSources(), catalogs);
        return new SubscriberPolicy(properties.isEnabled(), enabledSources);
    }

    @Bean
    @ConditionalOnMissingBean
    public Clock subscriberClock() {
        return Clock.systemUTC();
    }

    @Bean
    @ConditionalOnMissingBean
    public SubscriberService subscriberService(
            ObjectProvider<SubscriberStore> storeProvider,
            ObjectProvider<SubscriberStoreFactory> storeFactoryProvider,
            Clock clock,
            ApplicationEventPublisher eventPublisher,
            SubscriberPolicy policy
    ) {
        List<SubscriberStore> stores = storeProvider.orderedStream().toList();
        Optional<SubscriberStore> store;
        if (stores.size() == 1) {
            store = Optional.of(stores.getFirst());
        } else if (!policy.enabled()) {
            store = Optional.empty();
        } else if (!stores.isEmpty()) {
            throw new IllegalStateException(
                    "Subscriber signups are enabled but multiple SubscriberStore beans are configured");
        } else {
            List<SubscriberStoreFactory> configuredFactories = storeFactoryProvider.orderedStream()
                    .filter(SubscriberStoreFactory::isConfigured)
                    .toList();
            if (configuredFactories.size() > 1) {
                throw new IllegalStateException(
                        "Subscriber signups are enabled but multiple subscriber storage configurations are active");
            }
            if (configuredFactories.isEmpty()) {
                throw new IllegalStateException(
                        "Subscriber signups are enabled but no SubscriberStore is configured");
            }
            store = Optional.of(configuredFactories.getFirst().createStore());
        }
        return new SubscriberService(store, clock, eventPublisher, policy);
    }

    private static Collection<SubscriberSource> resolveEnabledSources(
            Collection<String> enabledSourceSlugs,
            List<SubscriberSourceCatalog> catalogs
    ) {
        Map<String, SubscriberSource> registeredSources = new LinkedHashMap<>();
        for (SubscriberSourceCatalog catalog : catalogs) {
            Collection<? extends SubscriberSource> catalogSources = catalog.sources();
            if (catalogSources == null) {
                throw new IllegalStateException("SubscriberSourceCatalog.sources() must not return null");
            }
            for (SubscriberSource source : catalogSources) {
                if (source == null) {
                    throw new IllegalStateException("Subscriber source catalogs must provide nonblank sources");
                }
                String slug = source.slug();
                if (slug == null || slug.isBlank()) {
                    throw new IllegalStateException("Subscriber source catalogs must provide nonblank sources");
                }
                String normalizedSlug = normalize(slug);
                SubscriberSource previous = registeredSources.putIfAbsent(normalizedSlug, source);
                if (previous != null) {
                    throw new IllegalStateException("Duplicate subscriber source slug registered: " + normalizedSlug);
                }
            }
        }

        if (enabledSourceSlugs == null || enabledSourceSlugs.isEmpty()) {
            return List.of();
        }
        if (catalogs.isEmpty()) {
            return enabledSourceSlugs.stream()
                    .map(source -> (SubscriberSource) SimpleSubscriberSource.of(source))
                    .toList();
        }

        List<SubscriberSource> sources = new ArrayList<>();
        for (String enabledSourceSlug : enabledSourceSlugs) {
            if (enabledSourceSlug == null || enabledSourceSlug.isBlank()) {
                throw new IllegalStateException("Configured subscriber enabled-sources values must not be blank");
            }
            String normalizedSlug = normalize(enabledSourceSlug);
            SubscriberSource source = registeredSources.get(normalizedSlug);
            if (source == null) {
                throw new IllegalStateException("Configured subscriber source '" + enabledSourceSlug
                        + "' is not registered; add it to @EnableSubscriberSources or a SubscriberSourceCatalog bean");
            }
            sources.add(source);
        }
        return sources;
    }

    private static String normalize(String slug) {
        return slug.trim().toLowerCase(Locale.ROOT);
    }
}