package com.damgoodsoftware.googlesheets.autoconfigure;

import com.damgoodsoftware.googleapis.autoconfigure.GoogleApisAutoConfiguration;
import com.damgoodsoftware.googleapis.autoconfigure.GoogleApisProperties;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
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
 * Auto-configures the Google Sheets API client using Application Default Credentials.
 */
@AutoConfiguration(after = GoogleApisAutoConfiguration.class)
@ConditionalOnClass({Sheets.class, GoogleCredentials.class})
@ConditionalOnProperty(prefix = "damgood.google.sheets", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(GoogleSheetsProperties.class)
public class GoogleSheetsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(GoogleSheetsSettings.class)
    public GoogleSheetsSettings googleSheetsSettings(
            GoogleSheetsProperties sheetsProperties, GoogleApisProperties googleApisProperties) {
        return new GoogleSheetsSettings(sheetsProperties, googleApisProperties);
    }

    @Bean
    @Lazy
    @ConditionalOnMissingBean(Sheets.class)
    public Sheets googleSheetsClient(GoogleSheetsSettings settings, GoogleCredentials credentials)
            throws GeneralSecurityException {
        GoogleCredentials scopedCredentials =
                credentials.createScoped(Collections.singleton(SheetsScopes.SPREADSHEETS));

        return new Sheets.Builder(
                        new NetHttpTransport(),
                        GsonFactory.getDefaultInstance(),
                        new HttpCredentialsAdapter(scopedCredentials))
                .setApplicationName(settings.applicationName())
                .build();
    }
}
