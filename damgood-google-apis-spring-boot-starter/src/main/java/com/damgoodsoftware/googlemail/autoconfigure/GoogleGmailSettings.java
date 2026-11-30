package com.damgoodsoftware.googlemail.autoconfigure;

import com.damgoodsoftware.googleapis.autoconfigure.GoogleApisProperties;

/**
 * Resolved settings for the Google Gmail API client.
 */
public record GoogleGmailSettings(String applicationName) {

    public GoogleGmailSettings(GoogleGmailProperties gmailProperties, GoogleApisProperties googleApisProperties) {
        this(
                gmailProperties.applicationName() != null
                        ? gmailProperties.applicationName()
                        : googleApisProperties.applicationName());
    }
}
