package com.loantracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.loantracker.dto.CardRequest;
import com.loantracker.exception.ApiException;
import com.loantracker.model.CreditCard;
import com.loantracker.repository.CardRepository;

@ExtendWith(MockitoExtension.class)
class CardServiceTests {

    @Mock
    private CardRepository repository;

    @Test
    void rejectsCardLimitAndFullCardNumber() {
        CardService cardService = new CardService(null);
        CardRequest negative = new CardRequest(
                "Valid Card", "Bank", new BigDecimal("-1"), 28, 5);

        ApiException negativeLimit = assertThrows(
                ApiException.class,
                () -> cardService.create(negative));
        assertEquals(HttpStatus.BAD_REQUEST, negativeLimit.getStatus());

        ApiException fullNumber = assertThrows(
                ApiException.class,
                () -> CardService.validateSensitiveText(
                        "4111 1111 1111 1111"));
        assertEquals(HttpStatus.BAD_REQUEST, fullNumber.getStatus());
    }

    @Test
    void usesShortMonthLastDayAndNextMonthDue() {
        assertEquals(
                "2026-02-28",
                CardService.calendarDay(YearMonth.of(2026, 2), 31).toString());
        assertEquals(
                "2026-04",
                CardService.paymentDueMonth(
                        YearMonth.of(2026, 3), 25, 5).toString());
        assertEquals(
                "2026-03",
                CardService.paymentDueMonth(
                        YearMonth.of(2026, 3), 5, 25).toString());
    }

    @Test
    void deleteBlocksCardWithPayments() throws Exception {
        UUID id = UUID.randomUUID();
        CreditCard card = new CreditCard(
                id, "Monthly Card", "Bank",
                new BigDecimal("50000"), 25, 5);
        when(repository.findById(id)).thenReturn(Optional.of(card));
        when(repository.hasPayments(id)).thenReturn(true);

        CardService service = new CardService(repository);
        ApiException exception = assertThrows(
                ApiException.class, () -> service.delete(id));
        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
    }
}
