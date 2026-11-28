package com.damgoodsoftware.subscriber;

/**
 * Identifies where a subscriber signed up.
 *
 * <p>Consuming applications can implement this interface with an enum for known sources,
 * or use {@link SimpleSubscriberSource} for dynamic or ad-hoc slugs. The source remains
 * typed inside the subscriber library; storage and messaging adapters can persist its slug.
 */
@FunctionalInterface
public interface SubscriberSource {

    /**
     * Returns the stable slug identifying this signup source.
     */
    String slug();
}
