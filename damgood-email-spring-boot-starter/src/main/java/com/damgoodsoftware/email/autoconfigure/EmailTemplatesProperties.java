package com.damgoodsoftware.email.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "damgood.email.templates")
public record EmailTemplatesProperties(
        @DefaultValue("true") boolean enabled, @DefaultValue Thymeleaf thymeleaf) {

    public record Thymeleaf(
            @DefaultValue("true") boolean enabled,
            @DefaultValue("classpath:/templates/email/") String prefix) {}
}
