package com.loantracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.loantracker.dto.CardPaymentRequest;
import com.loantracker.exception.ApiException;
import com.loantracker.model.CardPayment;
import com.loantracker.model.CreditCard;
import com.loantracker.repository.CardPaymentRepository;
import com.loantracker.repository.CardRepository;

@ExtendWith(MockitoExtension.class)
class CardPaymentServiceTests {

    @Mock
    private CardPaymentRepository paymentRepository;

    @Mock
    private CardRepository cardRepository;

    @Test
    void partialThenPaidThenDuplicateThenOverpayment() throws Exception {
        UUID cardId = UUID.randomUUID();
        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();
        YearMonth month = YearMonth.of(2026, 12);
        CreditCard card = new CreditCard(
                cardId, "Monthly Card", "Bank",
                new BigDecimal("50000"), 25, 5);
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(paymentRepository.findById(firstId)).thenReturn(Optional.empty());
        when(paymentRepository.findById(secondId))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(new CardPayment(
                        secondId, cardId, month, new BigDecimal("10000"),
                        new BigDecimal("6000"), "PAID",
                        java.time.LocalDate.of(2026, 12, 15), null)));
        when(paymentRepository.findPair(cardId, month))
                .thenReturn(List.of())
                .thenReturn(List.of(new CardPayment(
                        firstId, cardId, month, new BigDecimal("10000"),
                        new BigDecimal("4000"), "PARTIAL", null, null)))
                .thenReturn(List.of(
                        new CardPayment(firstId, cardId, month,
                                new BigDecimal("10000"), new BigDecimal("4000"), "PARTIAL", null, null),
                        new CardPayment(secondId, cardId, month,
                                new BigDecimal("10000"), new BigDecimal("6000"), "PAID", null, null)));

        CardPaymentService service =
                new CardPaymentService(paymentRepository, cardRepository);

        var partial = service.create(request(
                firstId, cardId, month, new BigDecimal("10000"),
                new BigDecimal("4000")));
        assertEquals("PARTIAL", partial.status());

        var paid = service.create(request(
                secondId, cardId, month, new BigDecimal("10000"),
                new BigDecimal("6000")));
        assertEquals("PAID", paid.status());

        var resend = service.create(request(
                secondId, cardId, month, new BigDecimal("10000"),
                new BigDecimal("6000")));
        assertEquals(secondId, resend.id());

        UUID overpaymentId = UUID.randomUUID();
        when(paymentRepository.findById(overpaymentId)).thenReturn(Optional.empty());
        ApiException overpayment = assertThrows(ApiException.class,
                () -> service.create(request(
                        overpaymentId, cardId, month, new BigDecimal("10000"),
                        new BigDecimal("0.01"))));
        assertEquals(HttpStatus.CONFLICT, overpayment.getStatus());
    }

    private CardPaymentRequest request(
            UUID id,
            UUID cardId,
            YearMonth month,
            BigDecimal bill,
            BigDecimal paid) {
        return new CardPaymentRequest(
                id,
                cardId,
                month,
                bill,
                paid,
                paid.signum() == 0 ? null : java.time.LocalDate.of(2026, 12, 15),
                null);
    }
}
