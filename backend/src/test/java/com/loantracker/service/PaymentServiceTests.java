package com.loantracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.loantracker.dto.PaymentRequest;
import com.loantracker.dto.PaymentResponse;
import com.loantracker.exception.ApiException;
import com.loantracker.model.Loan;
import com.loantracker.model.Payment;
import com.loantracker.repository.LoanRepository;
import com.loantracker.repository.PaymentRepository;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTests {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private LoanRepository loanRepository;

    @Test
    void partialThenPaidThenDuplicateThenOverpayment() throws Exception {
        UUID loanId = UUID.randomUUID();
        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();
        YearMonth month = YearMonth.of(2026, 12);
        Loan loan = loan(
                loanId,
                YearMonth.of(2026, 1),
                YearMonth.of(2027, 1),
                new BigDecimal("10000"));

        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(paymentRepository.findById(firstId)).thenReturn(Optional.empty());
        when(paymentRepository.findPair(loanId, month))
                .thenReturn(List.of())
                .thenReturn(List.of(payment(firstId, loanId, month,
                        new BigDecimal("10000"), new BigDecimal("4000"), "PARTIAL")))
                .thenReturn(List.of(
                        payment(firstId, loanId, month,
                                new BigDecimal("10000"), new BigDecimal("4000"), "PARTIAL"),
                        payment(secondId, loanId, month,
                                new BigDecimal("10000"), new BigDecimal("6000"), "PAID")));
        when(paymentRepository.findById(secondId))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(payment(secondId, loanId, month,
                        new BigDecimal("10000"), new BigDecimal("6000"), "PAID")));

        PaymentService service = new PaymentService(paymentRepository, loanRepository);

        PaymentResponse partial = service.create(request(
                firstId, loanId, month, new BigDecimal("4000")));
        assertEquals("PARTIAL", partial.status());

        PaymentResponse paid = service.create(request(
                secondId, loanId, month, new BigDecimal("6000")));
        assertEquals("PAID", paid.status());

        PaymentResponse resend = service.create(request(
                secondId, loanId, month, new BigDecimal("6000")));
        assertEquals(secondId, resend.id());

        UUID overpaymentId = UUID.randomUUID();
        when(paymentRepository.findById(overpaymentId)).thenReturn(Optional.empty());
        ApiException overpayment = assertThrows(ApiException.class,
                () -> service.create(request(
                        overpaymentId, loanId, month, new BigDecimal("0.01"))));
        assertEquals(HttpStatus.CONFLICT, overpayment.getStatus());
    }

    @Test
    void rejectsNegativeAmountOutsideScheduleAndMissingPaymentDate() throws Exception {
        UUID loanId = UUID.randomUUID();
        YearMonth month = YearMonth.of(2026, 12);
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan(
                loanId,
                YearMonth.of(2026, 1),
                YearMonth.of(2027, 1),
                new BigDecimal("10000"))));

        PaymentService service = new PaymentService(paymentRepository, loanRepository);

        assertThrows(ApiException.class, () -> service.create(
                new PaymentRequest(UUID.randomUUID(), loanId, month, null,
                        new BigDecimal("-1"), null, null)));
        assertThrows(ApiException.class, () -> service.create(
                new PaymentRequest(UUID.randomUUID(), loanId, month, null,
                        new BigDecimal("100"), null, null)));
        assertThrows(ApiException.class, () -> service.create(
                new PaymentRequest(UUID.randomUUID(), loanId, YearMonth.of(2025, 12),
                        null, BigDecimal.ZERO, null, null)));
    }

    @Test
    void rejectsUnknownLoan() throws Exception {
        UUID loanId = UUID.randomUUID();
        UUID paymentId = UUID.randomUUID();
        YearMonth month = YearMonth.of(2026, 12);
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.empty());
        when(loanRepository.findById(loanId)).thenReturn(Optional.empty());

        PaymentService service = new PaymentService(paymentRepository, loanRepository);

        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(request(
                        paymentId, loanId, month, new BigDecimal("1000"))));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    @Test
    void rejectsDuplicateIdWithDifferentData() throws Exception {
        UUID loanId = UUID.randomUUID();
        UUID paymentId = UUID.randomUUID();
        YearMonth month = YearMonth.of(2026, 12);
        Payment existing = payment(
                paymentId, loanId, month,
                new BigDecimal("10000"), new BigDecimal("1000"), "PARTIAL");
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(existing));

        PaymentService service = new PaymentService(paymentRepository, loanRepository);

        ApiException exception = assertThrows(ApiException.class,
                () -> service.create(request(
                        paymentId, loanId, month, new BigDecimal("2000"))));
        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
    }

    private PaymentRequest request(
            UUID id,
            UUID loanId,
            YearMonth month,
            BigDecimal amount) {
        return new PaymentRequest(
                id,
                loanId,
                month,
                new BigDecimal("10000"),
                amount,
                amount.signum() == 0 ? null : LocalDate.of(2026, 12, 15),
                null);
    }

    private Loan loan(
            UUID id,
            YearMonth start,
            YearMonth end,
            BigDecimal emi) {
        return new Loan(
                id,
                "Home Loan",
                "Bank",
                new BigDecimal("100000"),
                emi,
                start.atDay(1),
                end.atEndOfMonth(),
                BigDecimal.ZERO,
                "HOME",
                "ACTIVE");
    }

    private Payment payment(
            UUID id,
            UUID loanId,
            YearMonth month,
            BigDecimal due,
            BigDecimal paid,
            String status) {
        return new Payment(
                id,
                loanId,
                month,
                due,
                paid,
                status,
                paid.signum() == 0 ? null : LocalDate.of(2026, 12, 15),
                null);
    }
}
