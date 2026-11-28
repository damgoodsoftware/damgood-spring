package com.damgoodsoftware.subscriber;

import java.util.Locale;

/**
 * A string-backed {@link SubscriberSource} that trims and lowercases its slug.
 */
public record SimpleSubscriberSource(String slug) implements SubscriberSource {

    public SimpleSubscriberSource {
        if (slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("SubscriberSource slug must not be null or blank");
        }
        slug = slug.trim().toLowerCase(Locale.ROOT);
    }

    public static SimpleSubscriberSource of(String slug) {
        return new SimpleSubscriberSource(slug);
    }
}
