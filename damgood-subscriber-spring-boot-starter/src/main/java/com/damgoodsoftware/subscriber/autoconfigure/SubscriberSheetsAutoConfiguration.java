package com.damgoodsoftware.subscriber.autoconfigure;

import com.damgoodsoftware.subscriber.SubscriberStore;
import com.google.api.services.sheets.v4.Sheets;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;

/**
 * Provides the Google Sheets subscriber-store candidate when Sheets settings are configured.
 */
@AutoConfiguration(afterName = "com.damgoodsoftware.googlesheets.autoconfigure.GoogleSheetsAutoConfiguration")
@ConditionalOnClass(Sheets.class)
public class SubscriberSheetsAutoConfiguration {

    @Bean
    SubscriberStoreFactory googleSheetsSubscriberStoreFactory(
            SubscribersProperties properties,
            ObjectProvider<Sheets> sheetsProvider
    ) {
        return new SubscriberStoreFactory() {
            @Override
            public boolean isConfigured() {
                var sheets = properties.getSheets();
                return properties.isEnabled()
                        && sheets.isEnabled()
                        && sheets.getSpreadsheetId() != null
                        && !sheets.getSpreadsheetId().isBlank();
            }

            @Override
            public SubscriberStore createStore() {
                Sheets sheets = sheetsProvider.getIfAvailable();
                if (sheets == null) {
                    throw new IllegalStateException(
                            "Google Sheets subscriber storage is configured but no Sheets client bean is available; "
                                    + "add the DamGood Google Sheets starter or provide a Sheets bean");
                }
                return new GoogleSheetsSubscriberStore(sheets, properties.getSheets());
            }
        };
    }
}