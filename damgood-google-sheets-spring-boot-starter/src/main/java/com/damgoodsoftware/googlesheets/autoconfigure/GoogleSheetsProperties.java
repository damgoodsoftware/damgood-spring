package com.damgoodsoftware.googlesheets.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for the Google Sheets API client.
 */
@ConfigurationProperties(prefix = "damgood.google.sheets")
public class GoogleSheetsProperties {

    private String applicationName;

    public String getApplicationName() {
        return applicationName;
    }

    public void setApplicationName(String applicationName) {
        this.applicationName = applicationName;
    }
}
