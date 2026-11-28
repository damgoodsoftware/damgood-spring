package com.damgoodsoftware.subscriber;

import java.util.Collection;

/**
 * Supplies the subscriber sources known to an application.
 */
@FunctionalInterface
public interface SubscriberSourceCatalog {

    Collection<? extends SubscriberSource> sources();
}
