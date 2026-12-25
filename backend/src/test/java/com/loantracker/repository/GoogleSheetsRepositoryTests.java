package com.loantracker.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.api.services.sheets.v4.model.AppendValuesResponse;
import com.loantracker.service.GoogleSheetsService;

@ExtendWith(MockitoExtension.class)
class GoogleSheetsRepositoryTests {

    @Mock
    private GoogleSheetsService sheetsService;

    @Test
    void updateByIdUsesCurrentRowNumber() throws Exception {
        when(sheetsService.read("Loans!A1:J")).thenReturn(List.of(
                List.of("Loan ID", "Loan Name"),
                List.of("loan-1", "Existing Loan")));

        GoogleSheetsRepository repository = new GoogleSheetsRepository(sheetsService);

        assertTrue(repository.updateById(
                "Loans!A1:J",
                0,
                "loan-1",
                List.of("loan-1", "Updated Loan")));
        verify(sheetsService).update(anyString(), any());
    }

    @Test
    void deleteByIdReturnsFalseWhenIdIsAbsent() throws Exception {
        when(sheetsService.read("Loans!A1:J")).thenReturn(List.of(
                List.of("Loan ID", "Loan Name")));

        GoogleSheetsRepository repository = new GoogleSheetsRepository(sheetsService);

        assertFalse(repository.deleteById("Loans!A1:J", 0, "missing", 123));
    }

    @Test
    void appendUnknownOutcomeIsVerifiedById() throws Exception {
        when(sheetsService.append("Loans!A:J", List.of(List.of("loan-1"))))
                .thenThrow(new SocketTimeoutException("timed out"));
        when(sheetsService.read(anyString()))
                .thenReturn(List.of(List.of("loan-1", "Existing Loan")));

        GoogleSheetsRepository repository = new GoogleSheetsRepository(sheetsService);

        AppendValuesResponse response = repository.appendAndVerify(
                "Loans!A:J",
                List.of(List.of("loan-1")),
                "Loans!A1:A",
                "loan-1",
                0);

        org.junit.jupiter.api.Assertions.assertNull(response);
    }

    @Test
    void unknownAppendOutcomeThrowsWhenIdDoesNotExist() throws Exception {
        IOException timeout = new SocketTimeoutException("timed out");
        when(sheetsService.append("Loans!A:J", List.of(List.of("loan-2"))))
                .thenThrow(timeout);
        when(sheetsService.read(anyString())).thenReturn(List.of());

        GoogleSheetsRepository repository = new GoogleSheetsRepository(sheetsService);

        org.junit.jupiter.api.Assertions.assertThrows(IOException.class,
                () -> repository.appendAndVerify(
                        "Loans!A:J",
                        List.of(List.of("loan-2")),
                        "Loans!A1:A",
                        "loan-2",
                        0));
    }
}
