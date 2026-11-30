package com.damgoodsoftware.email;

import java.util.Locale;

/**
 * A string-backed {@link EmailSource} that trims and lowercases its slug.
 */
public record SimpleEmailSource(String slug) implements EmailSource {

    public SimpleEmailSource {
        if (slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("EmailSource slug must not be null or blank");
        }
        slug = slug.trim().toLowerCase(Locale.ROOT);
    }

    public static SimpleEmailSource of(String slug) {
        return new SimpleEmailSource(slug);
    }
}
