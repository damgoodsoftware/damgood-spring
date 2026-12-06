package com.damgoodsoftware.email.autoconfigure;

import com.damgoodsoftware.email.EmailSendingException;
import com.damgoodsoftware.email.EmailSource;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.util.StringUtils;

/**
 * Configuration for email sender identities.
 */
@ConfigurationProperties(prefix = "damgood.email")
public record EmailProperties(@DefaultValue("true") boolean enabled, Map<String, SenderProperties> senders) {

    public EmailProperties {
        senders = senders == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(senders));
    }

    public SenderProperties requireSender(EmailSource source) {
        String slug = source.slug();
        if (!StringUtils.hasText(slug)) {
            throw new EmailSendingException("EmailSource slug must not be blank");
        }

        SenderProperties sender = senders.get(slug);
        if (sender == null || !StringUtils.hasText(sender.from())) {
            throw new EmailSendingException("No From address is configured for email source '" + slug + "'");
        }
        return sender;
    }

    /**
     * A configured sender identity selected by an {@link EmailSource} slug.
     */
    public record SenderProperties(String from, String fromName, String replyTo) {}
}
