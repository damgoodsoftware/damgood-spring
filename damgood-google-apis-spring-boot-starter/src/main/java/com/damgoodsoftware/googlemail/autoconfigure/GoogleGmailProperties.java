package com.damgoodsoftware.googlemail.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.ConstructorBinding;

/**
 * Configuration properties for the Google Gmail API client.
 */
@ConfigurationProperties(prefix = "damgood.google.gmail")
public record GoogleGmailProperties(String applicationName, String delegatedUser) {

    @ConstructorBinding
    public GoogleGmailProperties {}

    public GoogleGmailProperties(String applicationName) {
        this(applicationName, null);
    }

    public boolean hasDelegatedUser() {
        return delegatedUser != null && !delegatedUser.isBlank();
    }
}
