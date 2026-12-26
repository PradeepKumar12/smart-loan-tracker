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

import com.loantracker.dto.DashboardResponse;
import com.loantracker.model.CardPayment;
import com.loantracker.model.CreditCard;
import com.loantracker.model.Loan;
import com.loantracker.model.Payment;
import com.loantracker.repository.CardPaymentRepository;
import com.loantracker.repository.CardRepository;
import com.loantracker.repository.LoanRepository;
import com.loantracker.repository.PaymentRepository;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTests {

    @Mock
    private LoanRepository loanRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private CardRepository cardRepository;
    @Mock
    private CardPaymentRepository cardPaymentRepository;

    @Test
    void calculatesPartialLoanAndCardDues() throws Exception {
        UUID loanId = UUID.randomUUID();
        UUID cardId = UUID.randomUUID();
        YearMonth month = YearMonth.of(2026, 12);
        Loan loan = new Loan(
                loanId, "Home Loan", "Bank", new BigDecimal("100000"),
                new BigDecimal("10000"), LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1), BigDecimal.ZERO, "HOME", "ACTIVE");
        Payment first = new Payment(
                UUID.randomUUID(), loanId, month, new BigDecimal("10000"),
                new BigDecimal("4000"), "PARTIAL", LocalDate.of(2026, 12, 15), null);
        CreditCard card = new CreditCard(
                cardId, "Monthly Card", "Bank", new BigDecimal("50000"), 25, 5);
        CardPayment bill = new CardPayment(
                UUID.randomUUID(), cardId, month, new BigDecimal("10000"),
                new BigDecimal("4000"), "PARTIAL", LocalDate.of(2026, 12, 20), null);

        when(loanRepository.findAll()).thenReturn(List.of(loan));
        when(paymentRepository.findAll()).thenReturn(List.of(first));
        when(cardRepository.findAll()).thenReturn(List.of(card));
        when(cardPaymentRepository.findAll()).thenReturn(List.of(bill));

        DashboardService service = new DashboardService(
                loanRepository, paymentRepository, cardRepository,
                cardPaymentRepository, "2026-01");
        DashboardResponse response = service.dashboard(month);

        assertEquals(new BigDecimal("100000"),
                response.kpis().totalOriginalLoanAmount());
        assertEquals(new BigDecimal("10000"), response.kpis().totalEmiDue());
        assertEquals(new BigDecimal("4000"), response.kpis().totalLoanEmiPaid());
        assertEquals(new BigDecimal("116000"), response.kpis().totalUnpaidEmi());
        assertEquals(new BigDecimal("10000"), response.kpis().totalCreditCardBills());
        assertEquals(new BigDecimal("4000"), response.kpis().totalCreditCardPayments());
        assertEquals(new BigDecimal("6000"), response.kpis().totalCreditCardOutstanding());
        assertEquals(new BigDecimal("12000"), response.kpis().totalMonthlyPaymentDue());
        assertEquals("Not Available", response.kpis().outstandingPrincipal());
    }

    @Test
    void emptySheetsReturnZeroValues() throws Exception {
        when(loanRepository.findAll()).thenReturn(List.of());
        when(paymentRepository.findAll()).thenReturn(List.of());
        when(cardRepository.findAll()).thenReturn(List.of());
        when(cardPaymentRepository.findAll()).thenReturn(List.of());

        DashboardService service = new DashboardService(
                loanRepository, paymentRepository, cardRepository,
                cardPaymentRepository, "");
        DashboardResponse response = service.dashboard(YearMonth.of(2026, 12));

        assertEquals(BigDecimal.ZERO, response.kpis().totalOriginalLoanAmount());
        assertEquals(BigDecimal.ZERO, response.kpis().totalEmiDue());
        assertEquals(BigDecimal.ZERO, response.kpis().totalCreditCardBills());
        assertEquals(BigDecimal.ZERO, response.kpis().totalMonthlyPaymentDue());
    }

    @Test
    void monthBeforeTrackingStartWithoutRowsIsNotCountedAsUnpaid() throws Exception {
        UUID loanId = UUID.randomUUID();
        Loan loan = new Loan(
                loanId, "Old Loan", "Bank", new BigDecimal("100000"),
                new BigDecimal("10000"), LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1), BigDecimal.ZERO, "HOME", "ACTIVE");
        when(loanRepository.findAll()).thenReturn(List.of(loan));
        when(paymentRepository.findAll()).thenReturn(List.of());
        when(cardRepository.findAll()).thenReturn(List.of());
        when(cardPaymentRepository.findAll()).thenReturn(List.of());

        DashboardService service = new DashboardService(
                loanRepository, paymentRepository, cardRepository,
                cardPaymentRepository, "2026-04");

        DashboardResponse response = service.dashboard(YearMonth.of(2026, 3));
        assertEquals(BigDecimal.ZERO, response.kpis().totalUnpaidEmi());
    }
}
