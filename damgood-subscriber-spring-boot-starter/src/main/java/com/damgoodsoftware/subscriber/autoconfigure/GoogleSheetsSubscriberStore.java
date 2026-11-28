package com.damgoodsoftware.subscriber.autoconfigure;

import com.damgoodsoftware.subscriber.Subscriber;
import com.damgoodsoftware.subscriber.SubscriberStore;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Stores subscribers in a Google spreadsheet using column headers to map fields.
 */
public class GoogleSheetsSubscriberStore implements SubscriberStore {

    private static final Logger log = LoggerFactory.getLogger(GoogleSheetsSubscriberStore.class);

    private final Sheets sheets;
    private final SubscribersProperties.Sheets properties;

    public GoogleSheetsSubscriberStore(Sheets sheets, SubscribersProperties.Sheets properties) {
        this.sheets = Objects.requireNonNull(sheets, "sheets must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        if (properties.getSpreadsheetId() == null
                || properties.getSpreadsheetId().isBlank()) {
            throw new IllegalArgumentException("Subscriber Sheets storage requires a nonblank spreadsheet-id");
        }
        if (properties.getSheetName() == null || properties.getSheetName().isBlank()) {
            throw new IllegalArgumentException("Subscriber Sheets storage requires a nonblank sheet-name");
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        try {
            Map<String, Integer> headerIndex = fetchHeaderIndex();
            int emailColumn = requireEmailColumn(headerIndex);
            String columnNotation = getSheetColumnNotation(emailColumn);
            List<List<Object>> emailRows = fetchRange(
                    quoteSheetName(properties.getSheetName()) + "!" + columnNotation + "2:" + columnNotation);

            String target = normalize(email);
            return emailRows.stream()
                    .filter(row -> !row.isEmpty())
                    .map(row -> normalize(row.getFirst().toString()))
                    .anyMatch(target::equals);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to check existing subscribers in Google Sheets", e);
        }
    }

    @Override
    public void save(Subscriber subscriber) {
        var columns = properties.getColumns();
        try {
            Map<String, Integer> headerIndex = fetchHeaderIndex();
            int emailColumn = requireEmailColumn(headerIndex);
            Integer timestampColumn = findColumnIndex(headerIndex, columns.getTimestamp());
            Integer sourceColumn = findColumnIndex(headerIndex, columns.getSource());

            int maxColumn = Math.max(
                    emailColumn,
                    Math.max(timestampColumn != null ? timestampColumn : 0, sourceColumn != null ? sourceColumn : 0));
            List<Object> row = new ArrayList<>(Collections.nCopies(maxColumn + 1, ""));
            row.set(emailColumn, sanitizeCell(subscriber.email()));
            if (timestampColumn != null) {
                row.set(timestampColumn, subscriber.subscribedAt().toString());
            }
            if (sourceColumn != null) {
                row.set(sourceColumn, sanitizeCell(normalize(subscriber.source().slug())));
            }

            var body = new ValueRange().setValues(List.of(row));
            sheets.spreadsheets()
                    .values()
                    .append(
                            properties.getSpreadsheetId(),
                            quoteSheetName(properties.getSheetName()) + "!A:" + getSheetColumnNotation(maxColumn),
                            body)
                    .setValueInputOption("USER_ENTERED")
                    .setInsertDataOption("INSERT_ROWS")
                    .execute();

            log.info(
                    "Saved subscriber from '{}' to sheet '{}'",
                    normalize(subscriber.source().slug()),
                    properties.getSheetName());
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to append subscriber to Google Sheets", e);
        }
    }

    private Map<String, Integer> fetchHeaderIndex() throws IOException {
        List<List<Object>> headerRows = fetchRange(quoteSheetName(properties.getSheetName()) + "!1:1");
        return headerRows.isEmpty() ? Map.of() : parseHeaderIndex(headerRows.getFirst());
    }

    private List<List<Object>> fetchRange(String range) throws IOException {
        ValueRange response = sheets.spreadsheets()
                .values()
                .get(properties.getSpreadsheetId(), range)
                .execute();
        return response.getValues() != null ? response.getValues() : List.of();
    }

    private int requireEmailColumn(Map<String, Integer> headerIndex) {
        Integer emailColumn =
                findColumnIndex(headerIndex, properties.getColumns().getEmail());
        if (emailColumn == null) {
            throw new IllegalStateException("Required column '"
                    + properties.getColumns().getEmail() + "' not found in sheet '" + properties.getSheetName() + "'");
        }
        return emailColumn;
    }

    private static Map<String, Integer> parseHeaderIndex(List<Object> headers) {
        Map<String, Integer> indexMap = new HashMap<>();
        for (int i = 0; i < headers.size(); i++) {
            String header = normalize(headers.get(i).toString());
            if (!header.isEmpty()) {
                indexMap.putIfAbsent(header, i);
            }
        }
        return indexMap;
    }

    private static Integer findColumnIndex(Map<String, Integer> headerIndex, String columnName) {
        if (columnName == null || columnName.isBlank()) {
            return null;
        }
        return headerIndex.get(normalize(columnName));
    }

    private static String getSheetColumnNotation(int columnIndex) {
        StringBuilder column = new StringBuilder();
        int index = columnIndex;
        while (index >= 0) {
            column.insert(0, (char) ('A' + (index % 26)));
            index = (index / 26) - 1;
        }
        return column.toString();
    }

    private static String quoteSheetName(String sheetName) {
        return "'" + sheetName.replace("'", "''") + "'";
    }

    private static String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private static String sanitizeCell(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        char first = value.charAt(0);
        if (first == '=' || first == '+' || first == '-' || first == '@') {
            return "'" + value;
        }
        return value;
    }
}
