package com.damgoodsoftware.googlesheets.autoconfigure;

import com.damgoodsoftware.googleapis.autoconfigure.GoogleApisProperties;

/**
 * Resolved settings for the Google Sheets API client.
 */
public record GoogleSheetsSettings(String applicationName) {

    public GoogleSheetsSettings(GoogleSheetsProperties sheetsProperties, GoogleApisProperties googleApisProperties) {
        this(
                sheetsProperties.applicationName() != null
                        ? sheetsProperties.applicationName()
                        : googleApisProperties.applicationName());
    }
}
