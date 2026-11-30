package com.damgoodsoftware.email;

/**
 * Identifies the configured sender identity for an email message.
 *
 * <p>The slug selects only the configured sender identity: the From address, optional From name, and optional
 * Reply-To address.
 *
 * <p>Transport credentials are configured separately by the selected transport and are not part of a sender profile.
 */
@FunctionalInterface
public interface EmailSource {

    /**
     * Returns the stable slug identifying this email source.
     */
    String slug();
}
