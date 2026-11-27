package com.damgoodsoftware.subscriber;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Defines whether subscriber signups and their sources are allowed.
 */
public final class SubscriberPolicy {

    private final boolean enabled;
    private final List<SubscriberSource> enabledSources;

    public SubscriberPolicy(boolean enabled, Collection<? extends SubscriberSource> enabledSources) {
        this.enabled = enabled;
        List<SubscriberSource> sources = new ArrayList<>();
        if (enabledSources != null) {
            for (SubscriberSource source : enabledSources) {
                source = Objects.requireNonNull(source, "enabled source must not be null");
                requireNonblankSlug(source.slug());
                sources.add(source);
            }
        }
        this.enabledSources = List.copyOf(sources);
    }

    public boolean enabled() {
        return enabled;
    }

    /**
     * Returns whether a nonblank source is allowed. An empty allow-list permits any source
     * when subscriber signups are enabled.
     */
    public boolean isSourceEnabled(SubscriberSource source) {
        if (!enabled || source == null) {
            return false;
        }
        String slug = source.slug();
        if (slug == null || slug.isBlank()) {
            return false;
        }
        String normalizedSlug = normalize(slug);
        return enabledSources.isEmpty() || enabledSources.stream()
                .anyMatch(enabledSource -> normalize(enabledSource.slug()).equals(normalizedSlug));
    }

    /**
     * Convenience overload for callers that represent sources as slugs.
     */
    public boolean isSourceEnabled(String source) {
        return source != null && !source.isBlank() && isSourceEnabled(SimpleSubscriberSource.of(source));
    }

    private static void requireNonblankSlug(String slug) {
        if (slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("enabled source slug must not be blank");
        }
    }

    private static String normalize(String slug) {
        return slug.trim().toLowerCase(Locale.ROOT);
    }
}