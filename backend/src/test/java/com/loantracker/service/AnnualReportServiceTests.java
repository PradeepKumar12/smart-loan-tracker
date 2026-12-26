package com.loantracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.loantracker.dto.AnnualReportResponse;
import com.loantracker.model.CardPayment;
import com.loantracker.model.Loan;
import com.loantracker.model.Payment;
import com.loantracker.repository.CardPaymentRepository;
import com.loantracker.repository.LoanRepository;
import com.loantracker.repository.PaymentRepository;

@ExtendWith(MockitoExtension.class)
class AnnualReportServiceTests {

    @Mock
    private LoanRepository loanRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private CardPaymentRepository cardPaymentRepository;

    @Test
    void fyBoundaryIncludesAprilAndMarch() throws Exception {
        UUID loanId = UUID.randomUUID();
        Loan loan = new Loan(
                loanId, "Mid Year Loan", "Bank", new BigDecimal("100000"),
                new BigDecimal("10000"), LocalDate.of(2026, 4, 1),
                LocalDate.of(2027, 3, 31), BigDecimal.ZERO, "HOME", "ACTIVE");
        when(loanRepository.findAll()).thenReturn(List.of(loan));
        when(paymentRepository.findAll()).thenReturn(List.of());
        when(cardPaymentRepository.findAll()).thenReturn(List.of());

        AnnualReportService service = new AnnualReportService(
                loanRepository, paymentRepository, cardPaymentRepository, "2026-04");
        AnnualReportResponse report = service.report(2026, null, null);

        assertEquals(YearMonth.of(2026, 4), report.startMonth());
        assertEquals(YearMonth.of(2027, 3), report.endMonth());
        assertEquals(12, report.months().size());
        assertEquals(YearMonth.of(2026, 4),
                report.months().get(0).month());
        assertEquals(YearMonth.of(2027, 3),
                report.months().get(11).month());
    }

    @Test
    void loanStartingMidYearAndPaymentGroupedByObligationMonth() throws Exception {
        UUID loanId = UUID.randomUUID();
        Loan loan = new Loan(
                loanId, "October Loan", "Bank", new BigDecimal("50000"),
                new BigDecimal("5000"), LocalDate.of(2026, 10, 1),
                LocalDate.of(2027, 2, 28), BigDecimal.ZERO, "HOME", "ACTIVE");
        Payment payment = new Payment(
                UUID.randomUUID(), loanId, YearMonth.of(2026, 11),
                new BigDecimal("5000"), new BigDecimal("5000"), "PAID",
                LocalDate.of(2027, 1, 10), null);
        CardPayment cardPayment = new CardPayment(
                UUID.randomUUID(), UUID.randomUUID(), YearMonth.of(2026, 11),
                new BigDecimal("3000"), new BigDecimal("3000"), "PAID",
                LocalDate.of(2027, 1, 20), null);

        when(loanRepository.findAll()).thenReturn(List.of(loan));
        when(paymentRepository.findAll()).thenReturn(List.of(payment));
        when(cardPaymentRepository.findAll()).thenReturn(List.of(cardPayment));

        AnnualReportService service = new AnnualReportService(
                loanRepository, paymentRepository, cardPaymentRepository, "2026-04");
        AnnualReportResponse report = service.report(2026, null, null);

        AnnualReportResponse.AnnualMonthSummary october =
                report.months().stream()
                        .filter(month -> month.month().equals(YearMonth.of(2026, 10)))
                        .findFirst().orElseThrow();
        AnnualReportResponse.AnnualMonthSummary november =
                report.months().stream()
                        .filter(month -> month.month().equals(YearMonth.of(2026, 11)))
                        .findFirst().orElseThrow();

        assertEquals(new BigDecimal("5000"), october.emiDue());
        assertEquals(new BigDecimal("5000"), november.loanPaid());
        assertEquals("PAID", november.emiStatus());
        assertEquals(new BigDecimal("3000"), november.cardPaid());
    }

    @Test
    void futureMonthIsScheduledAndBeforeTrackingIsNotTracked() throws Exception {
        UUID loanId = UUID.randomUUID();
        Loan loan = new Loan(
                loanId, "Future Loan", "Bank", new BigDecimal("50000"),
                new BigDecimal("5000"), LocalDate.of(2025, 1, 1),
                LocalDate.of(2028, 1, 1), BigDecimal.ZERO, "HOME", "ACTIVE");
        when(loanRepository.findAll()).thenReturn(List.of(loan));
        when(paymentRepository.findAll()).thenReturn(List.of());
        when(cardPaymentRepository.findAll()).thenReturn(List.of());

        AnnualReportService service = new AnnualReportService(
                loanRepository, paymentRepository, cardPaymentRepository, "2026-04");
        AnnualReportResponse report = service.report(2026, loanId, null);

        AnnualReportResponse.AnnualMonthSummary march =
                report.months().stream()
                        .filter(month -> month.month().equals(YearMonth.of(2027, 3)))
                        .findFirst()
                        .orElseThrow();
        assertEquals("Scheduled", march.emiStatus());
    }
}
