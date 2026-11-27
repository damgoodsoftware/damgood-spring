package com.damgoodsoftware.subscriber;

import java.time.Instant;

/**
 * Represents a captured subscriber record passed to {@link SubscriberStore}.
 */
public record Subscriber(
        String email,
        SubscriberSource source,
        Instant subscribedAt
) {}