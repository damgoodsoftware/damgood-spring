package com.damgoodsoftware.subscriber.autoconfigure;

import com.damgoodsoftware.subscriber.Subscriber;
import com.damgoodsoftware.subscriber.SubscriberStore;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Stores subscribers in this application process; data is not durable or shared between instances.
 */
final class InMemorySubscriberStore implements SubscriberStore {

    private final ConcurrentMap<String, Subscriber> subscribers = new ConcurrentHashMap<>();

    @Override
    public boolean existsByEmail(String email) {
        return subscribers.containsKey(normalizeEmail(email));
    }

    @Override
    public void save(Subscriber subscriber) {
        Objects.requireNonNull(subscriber, "subscriber must not be null");
        subscribers.putIfAbsent(normalizeEmail(subscriber.email()), subscriber);
    }

    private static String normalizeEmail(String email) {
        Objects.requireNonNull(email, "email must not be null");
        if (email.isBlank()) {
            throw new IllegalArgumentException("email must not be blank");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
