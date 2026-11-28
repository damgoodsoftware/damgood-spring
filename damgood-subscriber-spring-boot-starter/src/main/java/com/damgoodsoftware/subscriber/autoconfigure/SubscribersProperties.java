package com.damgoodsoftware.subscriber.autoconfigure;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Spring Boot configuration for subscriber signups and storage.
 */
public class SubscribersProperties {

    private boolean enabled = true;
    private Set<String> enabledSources = Set.of();
    private Sheets sheets = new Sheets();
    private InMemory inMemory = new InMemory();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Set<String> getEnabledSources() {
        return enabledSources;
    }

    /**
     * Configured source slugs are resolved to typed {@code SubscriberSource} values when the policy is created.
     */
    public void setEnabledSources(Set<String> enabledSources) {
        this.enabledSources = enabledSources == null ? Set.of() : new LinkedHashSet<>(enabledSources);
    }

    public Sheets getSheets() {
        return sheets;
    }

    public void setSheets(Sheets sheets) {
        this.sheets = sheets == null ? new Sheets() : sheets;
    }

    public InMemory getInMemory() {
        return inMemory;
    }

    public void setInMemory(InMemory inMemory) {
        this.inMemory = inMemory == null ? new InMemory() : inMemory;
    }

    public static class InMemory {

        private boolean enabled;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    public static class Sheets {

        private boolean enabled = true;
        private String spreadsheetId;
        private String sheetName = "Sheet1";
        private Columns columns = new Columns();

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getSpreadsheetId() {
            return spreadsheetId;
        }

        public void setSpreadsheetId(String spreadsheetId) {
            this.spreadsheetId = spreadsheetId;
        }

        public String getSheetName() {
            return sheetName;
        }

        public void setSheetName(String sheetName) {
            this.sheetName = sheetName;
        }

        public Columns getColumns() {
            return columns;
        }

        public void setColumns(Columns columns) {
            this.columns = columns == null ? new Columns() : columns;
        }
    }

    public static class Columns {

        private String email = "Email";
        private String timestamp = "Timestamp";
        private String source = "Source Page";

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }
    }
}
