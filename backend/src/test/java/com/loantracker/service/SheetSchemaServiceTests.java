package com.loantracker.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SheetSchemaServiceTests {

    @Mock
    private GoogleSheetsService sheetsService;

    @Test
    void mismatchedHeaderStopsBeforeAnyWrite() throws Exception {
        when(sheetsService.sheetTitles()).thenReturn(List.of(
                "Loans", "Payments", "Cards", "Card Payments"));
        when(sheetsService.read("Loans!A1:J1")).thenReturn(List.of(
                List.of("Wrong Header", "Loan Name", "Bank", "Total Amount", "Monthly EMI",
                        "Start Date", "End Date", "Interest Rate", "Loan Type", "Status")));

        SheetSchemaService service = new SheetSchemaService(sheetsService);

        assertThrows(IllegalStateException.class, service::ensureSchema);
        verify(sheetsService, never()).addSheet(org.mockito.Mockito.anyString());
        verify(sheetsService, never()).append(
                org.mockito.Mockito.anyString(),
                org.mockito.Mockito.anyList());
    }

    @Test
    void emptyHeadersAreCreatedWithoutAddingSampleData() throws Exception {
        when(sheetsService.sheetTitles()).thenReturn(List.of());

        SheetSchemaService service = new SheetSchemaService(sheetsService);
        service.ensureSchema();

        verify(sheetsService).addSheet("Loans");
        verify(sheetsService).addSheet("Payments");
        verify(sheetsService).addSheet("Cards");
        verify(sheetsService).addSheet("Card Payments");
        verify(sheetsService, org.mockito.Mockito.times(4)).append(
                org.mockito.Mockito.anyString(),
                org.mockito.Mockito.anyList());
    }

    @Test
    void matchingHeadersCauseNoWrites() throws Exception {
        when(sheetsService.sheetTitles()).thenReturn(List.of(
                "Loans", "Payments", "Cards", "Card Payments"));
        when(sheetsService.read("Loans!A1:J1")).thenReturn(List.of(List.of(
                "Loan ID", "Loan Name", "Bank", "Total Amount", "Monthly EMI",
                "Start Date", "End Date", "Interest Rate", "Loan Type", "Status")));
        when(sheetsService.read("Payments!A1:H1")).thenReturn(List.of(List.of(
                "Payment ID", "Loan ID", "Month", "EMI Due", "Amount Paid",
                "Status", "Payment Date", "Notes")));
        when(sheetsService.read("Cards!A1:F1")).thenReturn(List.of(List.of(
                "Card ID", "Card Name", "Bank", "Credit Limit",
                "Statement Date", "Due Date")));
        when(sheetsService.read("Card Payments!A1:H1")).thenReturn(List.of(List.of(
                "Payment ID", "Card ID", "Month", "Bill Amount", "Amount Paid",
                "Status", "Payment Date", "Notes")));

        SheetSchemaService service = new SheetSchemaService(sheetsService);
        service.ensureSchema();

        verify(sheetsService, never()).addSheet(org.mockito.Mockito.anyString());
        verify(sheetsService, never()).append(
                org.mockito.Mockito.anyString(),
                org.mockito.Mockito.anyList());
    }
}
