package com.damgoodsoftware.subscriber;

/**
 * Storage abstraction for subscriber persistence.
 */
public interface SubscriberStore {

    boolean existsByEmail(String email);

    void save(Subscriber subscriber);
}
