package com.damgoodsoftware.subscriber;

/**
 * Published after a new subscriber has been saved.
 */
public record SubscriberJoinedEvent(Subscriber subscriber) {}
