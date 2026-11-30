package com.damgoodsoftware.googleapis.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Shared configuration properties for Google API clients.
 */
@ConfigurationProperties(prefix = "damgood.google.apis")
public record GoogleApisProperties(
        @DefaultValue("${spring.application.name:DamGood}") String applicationName) {}
