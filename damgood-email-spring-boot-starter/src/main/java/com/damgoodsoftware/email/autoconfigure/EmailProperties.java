package com.damgoodsoftware.email.autoconfigure;

import com.damgoodsoftware.email.EmailSendingException;
import com.damgoodsoftware.email.EmailSource;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

/**
 * Configuration for email sender identities.
 */
@ConfigurationProperties(prefix = "damgood.email")
public class EmailProperties {

    private boolean enabled = true;

    private Map<String, SenderProperties> senders = new LinkedHashMap<>();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Map<String, SenderProperties> getSenders() {
        return senders;
    }

    public void setSenders(Map<String, SenderProperties> senders) {
        this.senders = senders == null ? new LinkedHashMap<>() : new LinkedHashMap<>(senders);
    }

    public SenderProperties requireSender(EmailSource source) {
        String slug = source.slug();
        if (!StringUtils.hasText(slug)) {
            throw new EmailSendingException("EmailSource slug must not be blank");
        }

        SenderProperties sender = senders.get(slug);
        if (sender == null || !StringUtils.hasText(sender.getFrom())) {
            throw new EmailSendingException("No From address is configured for email source '" + slug + "'");
        }
        return sender;
    }

    /**
     * A configured sender identity selected by an {@link EmailSource} slug.
     */
    public static class SenderProperties {

        private String from;

        private String fromName;

        private String replyTo;

        public String getFrom() {
            return from;
        }

        public void setFrom(String from) {
            this.from = from;
        }

        public String getFromName() {
            return fromName;
        }

        public void setFromName(String fromName) {
            this.fromName = fromName;
        }

        public String getReplyTo() {
            return replyTo;
        }

        public void setReplyTo(String replyTo) {
            this.replyTo = replyTo;
        }
    }
}
