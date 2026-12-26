package com.loantracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.api.services.sheets.v4.model.AppendValuesResponse;
import com.loantracker.config.GoogleSheetsConfig.GoogleSheetProperties;

@ExtendWith(MockitoExtension.class)
class GoogleSheetsServiceTests {

    @Mock
    private Sheets sheets;

    @Mock
    private Sheets.Spreadsheets spreadsheets;

    @Mock
    private Sheets.Spreadsheets.Values values;

    @Mock
    private Sheets.Spreadsheets.Values.Get get;

    @Test
    void readReturnsValuesFromSheet() throws Exception {
        when(sheets.spreadsheets()).thenReturn(spreadsheets);
        when(spreadsheets.values()).thenReturn(values);
        when(values.get("sheet-1", "Loans!A1:J")).thenReturn(get);
        when(get.execute()).thenReturn(new ValueRange().setValues(
                List.of(List.of("loan-1", "Home Loan"))));

        GoogleSheetsService service = new GoogleSheetsService(
                sheets,
                new GoogleSheetProperties("sheet-1"));

        assertEquals(List.of(List.of("loan-1", "Home Loan")), service.read("Loans!A1:J"));
        verify(get).execute();
    }

    @Test
    void nonTransientTimeoutIsNotRetried() throws Exception {
        when(sheets.spreadsheets()).thenReturn(spreadsheets);
        when(spreadsheets.values()).thenReturn(values);
        when(values.get("sheet-1", "Loans!A1:J")).thenReturn(get);
        when(get.execute()).thenThrow(new IOException("permanent failure"));

        GoogleSheetsService service = new GoogleSheetsService(
                sheets,
                new GoogleSheetProperties("sheet-1"));

        assertThrows(IOException.class, () -> service.read("Loans!A1:J"));
        verify(get).execute();
    }

    @Test
    void socketTimeoutIsRetriedWithinBound() throws Exception {
        when(sheets.spreadsheets()).thenReturn(spreadsheets);
        when(spreadsheets.values()).thenReturn(values);
        when(values.get("sheet-1", "Loans!A1:J")).thenReturn(get);
        when(get.execute()).thenThrow(new SocketTimeoutException("timed out"));

        GoogleSheetsService service = new GoogleSheetsService(
                sheets,
                new GoogleSheetProperties("sheet-1"));

        assertThrows(SocketTimeoutException.class, () -> service.read("Loans!A1:J"));
        verify(get, org.mockito.Mockito.times(4)).execute();
    }

    @Test
    void rateLimitIsRetried() throws Exception {
        GoogleJsonResponseException exception =
                org.mockito.Mockito.mock(GoogleJsonResponseException.class);
        when(exception.getStatusCode()).thenReturn(429);

        when(sheets.spreadsheets()).thenReturn(spreadsheets);
        when(spreadsheets.values()).thenReturn(values);
        when(values.get("sheet-1", "Loans!A1:J")).thenReturn(get);
        when(get.execute())
                .thenThrow(exception)
                .thenReturn(new ValueRange().setValues(List.of(List.of("loan-1"))));

        GoogleSheetsService service = new GoogleSheetsService(
                sheets,
                new GoogleSheetProperties("sheet-1"));

        assertEquals(List.of(List.of("loan-1")), service.read("Loans!A1:J"));
        verify(get, org.mockito.Mockito.times(2)).execute();
    }

    @Test
    void appendUsesRawValueInputOption() throws Exception {
        when(sheets.spreadsheets()).thenReturn(spreadsheets);
        when(spreadsheets.values()).thenReturn(values);

        Sheets.Spreadsheets.Values.Append append =
                org.mockito.Mockito.mock(Sheets.Spreadsheets.Values.Append.class);
        when(values.append(
                org.mockito.Mockito.eq("sheet-1"),
                org.mockito.Mockito.eq("Loans!A:J"),
                org.mockito.ArgumentMatchers.any(ValueRange.class)))
                .thenReturn(append);
        when(append.setValueInputOption("RAW")).thenReturn(append);
        when(append.execute()).thenReturn(new AppendValuesResponse());

        GoogleSheetsService service = new GoogleSheetsService(
                sheets,
                new GoogleSheetProperties("sheet-1"));
        service.append("Loans!A:J", List.of(List.of("=SUM(A1:A2)", "Loan")));

        verify(append).setValueInputOption("RAW");
        verify(append).execute();
    }
}
