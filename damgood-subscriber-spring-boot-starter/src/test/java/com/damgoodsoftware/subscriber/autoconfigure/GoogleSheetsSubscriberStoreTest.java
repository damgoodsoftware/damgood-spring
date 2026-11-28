package com.damgoodsoftware.subscriber.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.damgoodsoftware.subscriber.SimpleSubscriberSource;
import com.damgoodsoftware.subscriber.Subscriber;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;

class GoogleSheetsSubscriberStoreTest {

    private Sheets sheets;
    private GoogleSheetsSubscriberStore store;

    @BeforeEach
    void setUp() {
        sheets = mock(Sheets.class, Answers.RETURNS_DEEP_STUBS);
        var properties = new SubscribersProperties.Sheets();
        properties.setSpreadsheetId("sheet-123");
        properties.setSheetName("Subscribers");
        properties.getColumns().setSource("Source");
        store = new GoogleSheetsSubscriberStore(sheets, properties);
    }

    @Test
    void saveMapsColumnsDynamicallyAndSanitizesFormulaCells() throws Exception {
        when(sheets.spreadsheets()
                        .values()
                        .get("sheet-123", "'Subscribers'!1:1")
                        .execute())
                .thenReturn(new ValueRange().setValues(List.of(List.of("Source", "Notes", "Email", "Timestamp"))));

        var subscriber = new Subscriber(
                "=evil@example.com", SimpleSubscriberSource.of("landing-soon"), Instant.parse("2026-11-24T16:10:00Z"));

        store.save(subscriber);

        ArgumentCaptor<ValueRange> bodyCaptor = ArgumentCaptor.forClass(ValueRange.class);
        verify(sheets.spreadsheets().values()).append(eq("sheet-123"), eq("'Subscribers'!A:D"), bodyCaptor.capture());
        assertThat(bodyCaptor.getValue().getValues())
                .containsExactly(List.of("landing-soon", "", "'=evil@example.com", "2026-11-24T16:10:00Z"));

        var appendCall = sheets.spreadsheets().values().append("sheet-123", "'Subscribers'!A:D", bodyCaptor.getValue());
        verify(appendCall.setValueInputOption("USER_ENTERED").setInsertDataOption("INSERT_ROWS"))
                .execute();
    }

    @Test
    void existsByEmailReadsOnlyEmailColumnAndMatchesCaseInsensitively() throws Exception {
        when(sheets.spreadsheets()
                        .values()
                        .get("sheet-123", "'Subscribers'!1:1")
                        .execute())
                .thenReturn(new ValueRange().setValues(List.of(List.of("Name", "Email", "Source"))));
        when(sheets.spreadsheets()
                        .values()
                        .get("sheet-123", "'Subscribers'!B2:B")
                        .execute())
                .thenReturn(new ValueRange()
                        .setValues(List.of(List.of("Alice@Example.com"), List.of("charlie@example.com"))));

        assertThat(store.existsByEmail("alice@example.com")).isTrue();
        assertThat(store.existsByEmail("bob@example.com")).isFalse();
    }

    @Test
    void existsByEmailHandlesColumnNotationBeyondZ() throws Exception {
        var headers = new ArrayList<>();
        for (int i = 0; i < 26; i++) {
            headers.add("Column " + i);
        }
        headers.add("Email");
        when(sheets.spreadsheets()
                        .values()
                        .get("sheet-123", "'Subscribers'!1:1")
                        .execute())
                .thenReturn(new ValueRange().setValues(List.of(headers)));
        when(sheets.spreadsheets()
                        .values()
                        .get("sheet-123", "'Subscribers'!AA2:AA")
                        .execute())
                .thenReturn(new ValueRange().setValues(List.of(List.of("user@example.com"))));

        assertThat(store.existsByEmail("user@example.com")).isTrue();
    }

    @Test
    void saveWithoutEmailHeaderFailsClearly() throws Exception {
        when(sheets.spreadsheets()
                        .values()
                        .get("sheet-123", "'Subscribers'!1:1")
                        .execute())
                .thenReturn(new ValueRange().setValues(List.of(List.of("Timestamp", "Source"))));

        var subscriber = new Subscriber("user@example.com", SimpleSubscriberSource.of("landing-soon"), Instant.now());

        assertThatThrownBy(() -> store.save(subscriber))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Email");
    }
}
