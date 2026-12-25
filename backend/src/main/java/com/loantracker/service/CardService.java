package com.loantracker.service;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.loantracker.dto.CardRequest;
import com.loantracker.dto.CardResponse;
import com.loantracker.exception.ApiException;
import com.loantracker.model.CreditCard;
import com.loantracker.repository.CardRepository;

@Service
@Lazy
public class CardService {

    private final CardRepository repository;

    public CardService(CardRepository repository) {
        this.repository = repository;
    }

    public List<CardResponse> list() throws IOException {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public CardResponse get(UUID id) throws IOException {
        return repository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Card not found."));
    }

    public CardResponse create(CardRequest request) throws IOException {
        validateSensitiveText(request.cardName());
        validate(request);
        CreditCard card = new CreditCard(
                UUID.randomUUID(),
                request.cardName().trim(),
                request.bank().trim(),
                request.creditLimit(),
                request.statementDate(),
                request.dueDate());
        repository.create(card);
        return toResponse(card);
    }

    public CardResponse update(UUID id, CardRequest request) throws IOException {
        validateSensitiveText(request.cardName());
        validate(request);
        if (repository.findById(id).isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Card not found.");
        }
        CreditCard card = new CreditCard(
                id, request.cardName().trim(), request.bank().trim(),
                request.creditLimit(), request.statementDate(), request.dueDate());
        if (!repository.update(id, card)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Card not found.");
        }
        return toResponse(card);
    }

    public void delete(UUID id) throws IOException {
        if (repository.findById(id).isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Card not found.");
        }
        if (repository.hasPayments(id)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "A card with payment records cannot be deleted.");
        }
        if (!repository.delete(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Card not found.");
        }
    }

    private void validate(CardRequest request) {
        if (request.creditLimit().signum() < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Credit Limit cannot be negative.");
        }
        if (request.statementDate() < 1 || request.statementDate() > 31
                || request.dueDate() < 1 || request.dueDate() > 31) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Statement Date and Due Date must be between 1 and 31.");
        }
    }

    public static void validateSensitiveText(String text) {
        if (text != null) {
            String digits = text.replace(" ", "").replace("-", "");
            int consecutive = 0;
            for (char character : digits.toCharArray()) {
                if (Character.isDigit(character)) {
                    consecutive++;
                    if (consecutive >= 12) {
                        throw new ApiException(HttpStatus.BAD_REQUEST,
                                "A full card number, CVV, PIN or OTP must not be stored.");
                    }
                } else {
                    consecutive = 0;
                }
            }
        }
    }

    public static java.time.LocalDate calendarDay(
            java.time.YearMonth month,
            int dayOfMonth) {
        int effectiveDay = Math.min(dayOfMonth, month.lengthOfMonth());
        return month.atDay(effectiveDay);
    }

    public static java.time.YearMonth paymentDueMonth(
            java.time.YearMonth statementMonth,
            int statementDate,
            int dueDate) {
        return dueDate > statementDate
                ? statementMonth
                : statementMonth.plusMonths(1);
    }

    private CardResponse toResponse(CreditCard card) {
        return new CardResponse(
                card.id(), card.cardName(), card.bank(), card.creditLimit(),
                card.statementDate(), card.dueDate());
    }
}
