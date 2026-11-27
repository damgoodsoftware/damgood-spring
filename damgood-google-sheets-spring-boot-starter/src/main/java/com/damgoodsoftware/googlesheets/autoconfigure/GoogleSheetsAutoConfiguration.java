package com.damgoodsoftware.googlesheets.autoconfigure;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

/**
 * Auto-configures the Google Sheets API client using Application Default Credentials.
 */
@AutoConfiguration
@ConditionalOnClass({Sheets.class, GoogleCredentials.class})
@ConditionalOnProperty(
        prefix = "damgood.google.sheets",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
@EnableConfigurationProperties(GoogleSheetsProperties.class)
public class GoogleSheetsAutoConfiguration {

    @Bean
    @Lazy
    @ConditionalOnMissingBean(Sheets.class)
    public Sheets googleSheetsClient(
            GoogleSheetsProperties properties,
            Environment environment,
            ObjectProvider<GoogleCredentials> credentialsProvider
    ) throws IOException, GeneralSecurityException {
        GoogleCredentials credentials = credentialsProvider.getIfAvailable();
        if (credentials == null) {
            credentials = GoogleCredentials.getApplicationDefault();
        }
        credentials = credentials.createScoped(Collections.singleton(SheetsScopes.SPREADSHEETS));

        String applicationName = properties.getApplicationName();
        if (!StringUtils.hasText(applicationName)) {
            applicationName = environment.getProperty("spring.application.name", "DamGood");
        }

        return new Sheets.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials))
                .setApplicationName(applicationName)
                .build();
    }
}