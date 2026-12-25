package com.loantracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.loantracker.dto.LoanRequest;
import com.loantracker.exception.ApiException;
import com.loantracker.model.Loan;
import com.loantracker.repository.LoanRepository;

@ExtendWith(MockitoExtension.class)
class LoanServiceTests {

    @Mock
    private LoanRepository repository;

    @Test
    void rejectsNegativeOrInvalidAmounts() {
        LoanService service = new LoanService(repository);
        LoanRequest request = request(
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ONE,
                "ACTIVE",
                true);

        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    void rejectsEndDateBeforeStartDate() {
        LoanService service = new LoanService(repository);
        LoanRequest request = new LoanRequest(
                "Home Loan", "Bank",
                new BigDecimal("100000"), new BigDecimal("1000"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 9, 1),
                BigDecimal.ZERO, "HOME", "ACTIVE", false);

        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    void completedStatusRequiresEndDateConfirmation() {
        LoanService service = new LoanService(repository);
        LoanRequest request = request(
                new BigDecimal("100000"),
                new BigDecimal("1000"),
                BigDecimal.ZERO,
                "COMPLETED",
                false);

        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    void deleteBlocksLoanWithPayments() throws Exception {
        UUID id = UUID.randomUUID();
        Loan existing = new Loan(
                id, "Home Loan", "Bank", new BigDecimal("100000"),
                new BigDecimal("1000"), LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1), BigDecimal.ZERO, "HOME", "ACTIVE");
        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(repository.hasPayments(id)).thenReturn(true);

        LoanService service = new LoanService(repository);
        ApiException exception = assertThrows(ApiException.class,
                () -> service.delete(id));

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
    }

    @Test
    void dateChangeBlocksExistingPaymentOutsideSchedule() throws Exception {
        UUID id = UUID.randomUUID();
        Loan existing = new Loan(
                id, "Home Loan", "Bank", new BigDecimal("100000"),
                new BigDecimal("1000"), LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1), BigDecimal.ZERO, "HOME", "ACTIVE");
        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(repository.paymentRows(id)).thenReturn(List.of(
                List.of("payment-id", id.toString(), "2025-12")));

        LoanService service = new LoanService(repository);
        LoanRequest request = request(
                new BigDecimal("100000"),
                new BigDecimal("1000"),
                BigDecimal.ZERO,
                "ACTIVE",
                true);

        ApiException exception = assertThrows(ApiException.class,
                () -> service.update(id, request));

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
    }

    private LoanRequest request(
            BigDecimal total,
            BigDecimal emi,
            BigDecimal interest,
            String status,
            boolean confirmed) {
        return new LoanRequest(
                "Home Loan",
                "Bank",
                total,
                emi,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                interest,
                "HOME",
                status,
                confirmed);
    }
}
