package com.damgoodsoftware.email.autoconfigure;

import com.damgoodsoftware.email.EmailSender;
import java.util.Arrays;
import java.util.Set;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.util.ClassUtils;

@AutoConfiguration(
        afterName = {
            "com.damgoodsoftware.email.autoconfigure.JavaMailEmailSenderAutoConfiguration",
            "com.damgoodsoftware.email.autoconfigure.GmailEmailSenderAutoConfiguration"
        })
@ConditionalOnProperty(prefix = "damgood.email", name = "enabled", havingValue = "true", matchIfMissing = true)
public class EmailTransportValidationAutoConfiguration {

    private static final String GMAIL_CLIENT_CLASS = "com.google.api.services.gmail.Gmail";

    private static final Set<String> AUTO_CONFIGURED_SENDER_TYPES = Set.of(
            "com.damgoodsoftware.email.sender.JavaMailEmailSender",
            "com.damgoodsoftware.email.sender.GmailApiEmailSender");

    @Bean
    SmartInitializingSingleton emailTransportValidator(ConfigurableApplicationContext context) {
        return () -> {
            boolean hasJavaMailSender = context.getBeanFactory()
                            .getBeanNamesForType(org.springframework.mail.javamail.JavaMailSender.class, true, false)
                            .length
                    > 0;
            boolean hasGmailClient = ClassUtils.isPresent(GMAIL_CLIENT_CLASS, context.getClassLoader())
                    && context.getBeanFactory()
                                    .getBeanNamesForType(
                                            ClassUtils.resolveClassName(GMAIL_CLIENT_CLASS, context.getClassLoader()),
                                            true,
                                            false)
                                    .length
                            > 0;

            if (hasJavaMailSender && hasGmailClient) {
                boolean onlyAutoConfiguredSenders = Arrays.stream(context.getBeanNamesForType(EmailSender.class))
                        .map(context::getBean)
                        .allMatch(sender -> AUTO_CONFIGURED_SENDER_TYPES.contains(
                                sender.getClass().getName()));
                if (onlyAutoConfiguredSenders) {
                    throw new IllegalStateException(
                            "Both JavaMailSender and Gmail clients are available for DamGood email. Configure only one transport or provide an EmailSender bean.");
                }
            }
        };
    }
}
