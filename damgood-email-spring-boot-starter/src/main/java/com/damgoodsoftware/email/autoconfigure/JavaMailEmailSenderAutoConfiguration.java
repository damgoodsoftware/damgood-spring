package com.damgoodsoftware.email.autoconfigure;

import com.damgoodsoftware.email.EmailSender;
import com.damgoodsoftware.email.sender.JavaMailEmailSender;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.javamail.JavaMailSender;

@AutoConfiguration(afterName = "org.springframework.boot.mail.autoconfigure.MailSenderAutoConfiguration")
@ConditionalOnClass(JavaMailSender.class)
@ConditionalOnBean(JavaMailSender.class)
@ConditionalOnProperty(prefix = "damgood.email", name = "enabled", havingValue = "true", matchIfMissing = true)
public class JavaMailEmailSenderAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(EmailSender.class)
    JavaMailEmailSender javaMailEmailSender(JavaMailSender javaMailSender, EmailProperties properties) {
        return new JavaMailEmailSender(javaMailSender, properties);
    }
}
