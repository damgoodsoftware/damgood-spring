package com.damgoodsoftware.subscriber.autoconfigure;

import com.damgoodsoftware.subscriber.SubscriberSource;
import com.damgoodsoftware.subscriber.SubscriberSourceCatalog;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

final class EnumSubscriberSourceCatalog implements SubscriberSourceCatalog {

    private final List<SubscriberSource> sources;

    EnumSubscriberSourceCatalog(Collection<Class<? extends SubscriberSource>> sourceTypes) {
        List<SubscriberSource> registeredSources = new ArrayList<>();
        for (Class<? extends SubscriberSource> sourceType : sourceTypes) {
            if (!sourceType.isEnum()) {
                throw new IllegalArgumentException(
                        "@EnableSubscriberSources only accepts enum types: " + sourceType.getName());
            }
            Object[] constants = sourceType.getEnumConstants();
            for (Object constant : constants) {
                registeredSources.add((SubscriberSource) constant);
            }
        }
        this.sources = List.copyOf(registeredSources);
    }

    @Override
    public Collection<? extends SubscriberSource> sources() {
        return sources;
    }
}
