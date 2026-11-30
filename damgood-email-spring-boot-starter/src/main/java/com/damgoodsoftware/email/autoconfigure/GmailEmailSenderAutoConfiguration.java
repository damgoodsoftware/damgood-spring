package com.damgoodsoftware.email.autoconfigure;

import com.damgoodsoftware.email.EmailSender;
import com.damgoodsoftware.email.sender.GmailApiEmailSender;
import com.google.api.services.gmail.Gmail;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(afterName = "com.damgoodsoftware.googlemail.autoconfigure.GoogleGmailAutoConfiguration")
@ConditionalOnClass(Gmail.class)
@ConditionalOnBean(Gmail.class)
@ConditionalOnProperty(prefix = "damgood.email", name = "enabled", havingValue = "true", matchIfMissing = true)
public class GmailEmailSenderAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(EmailSender.class)
    GmailApiEmailSender gmailApiEmailSender(Gmail gmail, EmailProperties properties) {
        return new GmailApiEmailSender(gmail, properties);
    }
}
