package com.loantracker.service;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Lazy;

import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.AppendValuesResponse;
import com.google.api.services.sheets.v4.model.BatchUpdateSpreadsheetRequest;
import com.google.api.services.sheets.v4.model.ClearValuesRequest;
import com.google.api.services.sheets.v4.model.UpdateValuesResponse;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.api.services.sheets.v4.model.Sheet;
import com.google.api.services.sheets.v4.model.Spreadsheet;
import com.google.api.services.sheets.v4.model.Request;
import com.google.api.services.sheets.v4.model.AddSheetRequest;
import com.google.api.services.sheets.v4.model.SheetProperties;
import com.loantracker.config.GoogleSheetsConfig.GoogleSheetProperties;

@Service
@Lazy
public class GoogleSheetsService {

    private static final int MAX_ATTEMPTS = 4;
    private static final long BASE_DELAY_MS = 250;

    private final Sheets sheets;
    private final GoogleSheetProperties properties;

    public GoogleSheetsService(Sheets sheets, GoogleSheetProperties properties) {
        this.sheets = sheets;
        this.properties = properties;
    }

    public List<List<Object>> read(String range) throws IOException {
        return execute(() -> {
            ValueRange values = sheets.spreadsheets().values()
                    .get(properties.sheetId(), range)
                    .execute();
            return values.getValues() == null ? List.of() : values.getValues();
        });
    }

    public AppendValuesResponse append(String range, List<List<Object>> values) throws IOException {
        return execute(() -> sheets.spreadsheets().values()
                .append(properties.sheetId(), range,
                        new ValueRange().setValues(values))
                .setValueInputOption("RAW")
                .execute());
    }

    public UpdateValuesResponse update(String range, List<List<Object>> values) throws IOException {
        return execute(() -> sheets.spreadsheets().values()
                .update(properties.sheetId(), range,
                        new ValueRange().setValues(values))
                .setValueInputOption("RAW")
                .execute());
    }

    public void clear(String range) throws IOException {
        executeVoid(() -> sheets.spreadsheets().values()
                .clear(properties.sheetId(), range, new ClearValuesRequest())
                .execute());
    }

    public void deleteRow(int sheetId, int rowNumber) throws IOException {
        executeVoid(() -> sheets.spreadsheets().batchUpdate(properties.sheetId(),
                        new BatchUpdateSpreadsheetRequest()
                                .setRequests(List.of(
                                        new com.google.api.services.sheets.v4.model.Request()
                                                .setDeleteDimension(
                                                        new com.google.api.services.sheets.v4.model.DeleteDimensionRequest()
                                                                .setRange(
                                                                        new com.google.api.services.sheets.v4.model.DimensionRange()
                                                                                .setSheetId(sheetId)
                                                                                .setDimension("ROWS")
                                                                                .setStartIndex(rowNumber - 1)
                                                                                .setEndIndex(rowNumber))))))
                .execute());
    }

    public List<String> sheetTitles() throws IOException {
        Spreadsheet spreadsheet = execute(() -> sheets.spreadsheets()
                .get(properties.sheetId())
                .setFields("sheets(properties(title))")
                .execute());
        return spreadsheet.getSheets() == null
                ? List.of()
                : spreadsheet.getSheets().stream()
                        .map(Sheet::getProperties)
                        .map(SheetProperties::getTitle)
                        .toList();
    }

    public void addSheet(String title) throws IOException {
        executeVoid(() -> sheets.spreadsheets().batchUpdate(
                        properties.sheetId(),
                        new BatchUpdateSpreadsheetRequest().setRequests(List.of(
                                new Request().setAddSheet(
                                        new AddSheetRequest()
                                                .setProperties(new SheetProperties().setTitle(title))))))
                .execute());
    }

    private <T> T execute(RetryOperation<T> operation) throws IOException {
        IOException lastException = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                return operation.run();
            } catch (GoogleJsonResponseException exception) {
                if (!isTransient(exception.getStatusCode()) || attempt == MAX_ATTEMPTS) {
                    throw exception;
                }
                lastException = exception;
            } catch (java.net.SocketTimeoutException exception) {
                if (attempt == MAX_ATTEMPTS) {
                    throw exception;
                }
                lastException = exception;
            } catch (IOException exception) {
                if (!isNetworkTimeoutOrTransient(exception) || attempt == MAX_ATTEMPTS) {
                    throw exception;
                }
                lastException = exception;
            }
            sleepBeforeRetry(attempt);
        }
        throw lastException;
    }

    private void executeVoid(VoidRetryOperation operation) throws IOException {
        execute(() -> {
            operation.run();
            return null;
        });
    }

    private boolean isTransient(int statusCode) {
        return statusCode == 429 || statusCode == 500 || statusCode == 502
                || statusCode == 503 || statusCode == 504;
    }

    private boolean isNetworkTimeoutOrTransient(IOException exception) {
        String message = exception.getMessage();
        return exception instanceof java.net.SocketTimeoutException
                || (message != null && message.toLowerCase().contains("timeout"));
    }

    private void sleepBeforeRetry(int attempt) {
        long exponential = BASE_DELAY_MS * (1L << (attempt - 1));
        long jitter = ThreadLocalRandom.current().nextLong(0, 250);
        try {
            Thread.sleep(exponential + jitter);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Google Sheets retry interrupted.", exception);
        }
    }

    @FunctionalInterface
    private interface RetryOperation<T> {
        T run() throws IOException;
    }

    @FunctionalInterface
    private interface VoidRetryOperation {
        void run() throws IOException;
    }
}
