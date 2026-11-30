package com.damgoodsoftware.googlesheets.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for the Google Sheets API client.
 */
@ConfigurationProperties(prefix = "damgood.google.sheets")
public record GoogleSheetsProperties(String applicationName) {}
