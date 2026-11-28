package com.damgoodsoftware.subscriber;

import java.time.Clock;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;

/**
 * Normalizes, deduplicates, and records subscriber signups through a configured store.
 */
public class SubscriberService {

    private static final Logger log = LoggerFactory.getLogger(SubscriberService.class);

    private final Optional<SubscriberStore> subscriberStore;
    private final Clock clock;
    private final ApplicationEventPublisher eventPublisher;
    private final SubscriberPolicy policy;

    public SubscriberService(
            SubscriberStore subscriberStore,
            Clock clock,
            ApplicationEventPublisher eventPublisher,
            SubscriberPolicy policy) {
        this(
                Optional.of(Objects.requireNonNull(subscriberStore, "subscriberStore must not be null")),
                clock,
                eventPublisher,
                policy);
    }

    public SubscriberService(
            Optional<SubscriberStore> subscriberStore,
            Clock clock,
            ApplicationEventPublisher eventPublisher,
            SubscriberPolicy policy) {
        this.subscriberStore = Objects.requireNonNull(subscriberStore, "subscriberStore must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "eventPublisher must not be null");
        this.policy = Objects.requireNonNull(policy, "policy must not be null");
        if (policy.enabled() && subscriberStore.isEmpty()) {
            throw new IllegalStateException("Subscriber signups are enabled but no SubscriberStore is configured");
        }
    }

    /**
     * Subscribes an email address from the given source slug.
     */
    public void subscribe(String email, String source) {
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("source must not be blank");
        }
        subscribe(email, SimpleSubscriberSource.of(source));
    }

    /**
     * Subscribes an email address from the given source. Duplicate emails are ignored.
     */
    public void subscribe(String email, SubscriberSource source) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email must not be blank");
        }
        Objects.requireNonNull(source, "source must not be null");

        String sourceSlug = source.slug();
        if (sourceSlug == null || sourceSlug.isBlank()) {
            throw new IllegalArgumentException("source must not be blank");
        }

        if (!policy.enabled()) {
            log.info("Subscriber signups are disabled; skipping submission");
            return;
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        String normalizedSource = sourceSlug.trim().toLowerCase(Locale.ROOT);
        if (!policy.isSourceEnabled(source)) {
            throw new IllegalArgumentException("source is not enabled");
        }

        var store = subscriberStore.orElseThrow();
        if (store.existsByEmail(normalizedEmail)) {
            log.info("Duplicate subscriber submission from '{}'; skipping", normalizedSource);
            return;
        }

        var subscriber = new Subscriber(normalizedEmail, source, clock.instant());
        store.save(subscriber);
        eventPublisher.publishEvent(new SubscriberJoinedEvent(subscriber));
    }
}
