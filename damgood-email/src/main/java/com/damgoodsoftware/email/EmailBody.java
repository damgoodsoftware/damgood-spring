package com.damgoodsoftware.email;

/**
 * The content of an email, with optional plain-text and HTML alternatives.
 *
 * @param text the plain-text body, or {@code null} if not provided
 * @param html the HTML body, or {@code null} if not provided
 */
public record EmailBody(String text, String html) {

    public EmailBody {
        if ((text == null || text.isBlank()) && (html == null || html.isBlank())) {
            throw new IllegalArgumentException("at least one of text or html must not be blank");
        }
    }
}
