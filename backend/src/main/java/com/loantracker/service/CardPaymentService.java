package com.loantracker.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.loantracker.dto.CardPaymentRequest;
import com.loantracker.dto.CardPaymentResponse;
import com.loantracker.exception.ApiException;
import com.loantracker.model.CardPayment;
import com.loantracker.repository.CardPaymentRepository;
import com.loantracker.repository.CardRepository;

@Service
@Lazy
public class CardPaymentService {

    private final CardPaymentRepository paymentRepository;
    private final CardRepository cardRepository;

    public CardPaymentService(
            CardPaymentRepository paymentRepository,
            CardRepository cardRepository) {
        this.paymentRepository = paymentRepository;
        this.cardRepository = cardRepository;
    }

    public List<CardPaymentResponse> list(UUID cardId, YearMonth month) throws IOException {
        return paymentRepository.findAll().stream()
                .filter(payment -> cardId == null || payment.cardId().equals(cardId))
                .filter(payment -> month == null || payment.month().equals(month))
                .map(this::toResponse)
                .toList();
    }

    public CardPaymentResponse get(UUID id) throws IOException {
        return paymentRepository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Card payment not found."));
    }

    public CardPaymentResponse create(CardPaymentRequest request) throws IOException {
        validateSensitiveText(request.notes());
        validateAmountAndDate(request.amountPaid(), request.paymentDate());

        java.util.Optional<CardPayment> existing = paymentRepository.findById(request.id());
        if (existing.isPresent()) {
            CardPayment payment = existing.get();
            boolean sameData = payment.cardId().equals(request.cardId())
                    && payment.month().equals(request.month())
                    && payment.amountPaid().compareTo(request.amountPaid()) == 0
                    && java.util.Objects.equals(payment.paymentDate(), request.paymentDate())
                    && java.util.Objects.equals(payment.notes(), request.notes())
                    && (request.billAmount() == null
                            || payment.billAmount().compareTo(request.billAmount()) == 0);
            if (!sameData) {
                throw new ApiException(HttpStatus.CONFLICT,
                        "Same Payment ID was already used with different data.");
            }
            return toResponse(payment);
        }

        cardRepository.findById(request.cardId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Card not found."));

        List<CardPayment> pair = paymentRepository.findPair(request.cardId(), request.month());
        BigDecimal bill = pair.isEmpty()
                ? request.billAmount()
                : pair.get(0).billAmount();
        if (bill == null) {
            bill = BigDecimal.ZERO;
        }
        if (bill.signum() < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Bill Amount cannot be negative.");
        }
        for (CardPayment payment : pair) {
            if (payment.billAmount().compareTo(bill) != 0) {
                throw new ApiException(HttpStatus.CONFLICT,
                        "Stored Bill Amount values disagree for this card and month.");
            }
        }

        BigDecimal paid = pair.stream()
                .map(CardPayment::amountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = bill.subtract(paid);
        if (request.amountPaid().compareTo(remaining) > 0) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Payment would exceed the remaining bill amount. Remaining: " + remaining);
        }

        BigDecimal totalPaid = paid.add(request.amountPaid());
        String status = status(bill, totalPaid);
        CardPayment payment = new CardPayment(
                request.id(), request.cardId(), request.month(), bill,
                request.amountPaid(), status, request.paymentDate(), request.notes());
        paymentRepository.create(payment);
        paymentRepository.updatePair(request.cardId(), request.month(), bill, status);
        return toResponse(payment);
    }

    public CardPaymentResponse update(UUID id, CardPaymentRequest request) throws IOException {
        validateSensitiveText(request.notes());
        validateAmountAndDate(request.amountPaid(), request.paymentDate());
        CardPayment existing = paymentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Card payment not found."));
        if (!existing.id().equals(request.id())) {
            throw new ApiException(HttpStatus.CONFLICT, "Payment ID cannot be changed.");
        }
        if (!existing.cardId().equals(request.cardId())
                || !existing.month().equals(request.month())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Editing cannot move a payment to a different card or month.");
        }

        List<CardPayment> pair = paymentRepository.findPair(request.cardId(), request.month());
        BigDecimal paid = pair.stream()
                .filter(payment -> !payment.id().equals(id))
                .map(CardPayment::amountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = existing.billAmount().subtract(paid);
        if (request.amountPaid().compareTo(remaining) > 0) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Payment would exceed the remaining bill amount. Remaining: " + remaining);
        }

        BigDecimal total = paid.add(request.amountPaid());
        String status = status(existing.billAmount(), total);
        CardPayment updated = new CardPayment(
                id, request.cardId(), request.month(), existing.billAmount(),
                request.amountPaid(), status, request.paymentDate(), request.notes());
        if (!paymentRepository.update(id, updated)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Card payment not found.");
        }
        paymentRepository.updatePair(request.cardId(), request.month(),
                existing.billAmount(), status);
        return toResponse(updated);
    }

    public void delete(UUID id) throws IOException {
        CardPayment existing = paymentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Card payment not found."));
        if (!paymentRepository.delete(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Card payment not found.");
        }
        List<CardPayment> remaining = paymentRepository.findPair(
                existing.cardId(), existing.month());
        BigDecimal total = remaining.stream()
                .map(CardPayment::amountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        String status = status(existing.billAmount(), total);
        paymentRepository.updatePair(existing.cardId(), existing.month(),
                existing.billAmount(), status);
    }

    private void validateAmountAndDate(BigDecimal amount, java.time.LocalDate date) {
        if (amount == null || amount.signum() < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Amount Paid cannot be negative.");
        }
        if (amount.signum() > 0 && date == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Payment Date is required when Amount Paid is greater than zero.");
        }
        if (amount.signum() == 0 && date != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Payment Date must be blank when Amount Paid is zero.");
        }
    }

    private void validateSensitiveText(String text) {
        CardService.validateSensitiveText(text);
    }

    private String status(BigDecimal bill, BigDecimal paid) {
        if (bill.signum() == 0 || paid.compareTo(bill) >= 0) {
            return "PAID";
        }
        if (paid.signum() == 0) {
            return "UNPAID";
        }
        return "PARTIAL";
    }

    private CardPaymentResponse toResponse(CardPayment payment) {
        return new CardPaymentResponse(
                payment.id(), payment.cardId(), payment.month(), payment.billAmount(),
                payment.amountPaid(), payment.status(),
                payment.paymentDate(), payment.notes());
    }
}
