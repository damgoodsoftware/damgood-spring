package com.damgoodsoftware.googlemail.autoconfigure;

import com.damgoodsoftware.googleapis.autoconfigure.GoogleApisAutoConfiguration;
import com.damgoodsoftware.googleapis.autoconfigure.GoogleApisProperties;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.GmailScopes;
import com.google.auth.Credentials;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;

/**
 * Auto-configures the Google Gmail API client using Application Default Credentials.
 */
@AutoConfiguration(after = GoogleApisAutoConfiguration.class)
@ConditionalOnClass({Gmail.class, GoogleCredentials.class})
@ConditionalOnProperty(prefix = "damgood.google.gmail", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(GoogleGmailProperties.class)
public class GoogleGmailAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(GoogleGmailSettings.class)
    public GoogleGmailSettings googleGmailSettings(
            GoogleGmailProperties gmailProperties, GoogleApisProperties googleApisProperties) {
        return new GoogleGmailSettings(gmailProperties, googleApisProperties);
    }

    @Bean
    @Lazy
    @ConditionalOnMissingBean(Gmail.class)
    public Gmail googleGmailClient(
            GoogleGmailSettings settings, GoogleGmailProperties gmailProperties, GoogleCredentials credentials)
            throws GeneralSecurityException, IOException {
        Credentials scopedCredentials;
        String delegatedUser = gmailProperties.delegatedUser();
        if (gmailProperties.hasDelegatedUser()) {
            scopedCredentials = GoogleGmailDelegatedCredentials.create(credentials, delegatedUser);
        } else {
            scopedCredentials = credentials.createScoped(Collections.singleton(GmailScopes.GMAIL_SEND));
        }

        return new Gmail.Builder(
                        new NetHttpTransport(),
                        GsonFactory.getDefaultInstance(),
                        new HttpCredentialsAdapter(scopedCredentials))
                .setApplicationName(settings.applicationName())
                .build();
    }
}
