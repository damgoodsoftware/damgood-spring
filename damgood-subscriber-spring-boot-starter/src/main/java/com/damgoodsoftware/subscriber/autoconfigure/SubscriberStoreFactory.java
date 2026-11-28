package com.damgoodsoftware.subscriber.autoconfigure;

import com.damgoodsoftware.subscriber.SubscriberStore;

interface SubscriberStoreFactory {

    boolean isConfigured();

    SubscriberStore createStore();
}
