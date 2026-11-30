package com.damgoodsoftware.googlemail.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for the Google Gmail API client.
 */
@ConfigurationProperties(prefix = "damgood.google.gmail")
public record GoogleGmailProperties(String applicationName) {}
