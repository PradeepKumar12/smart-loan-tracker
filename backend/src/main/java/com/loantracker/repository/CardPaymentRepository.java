package com.loantracker.repository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;

import com.loantracker.model.CardPayment;

@Repository
@Lazy
public class CardPaymentRepository {

    private final GoogleSheetsRepository sheets;

    public CardPaymentRepository(GoogleSheetsRepository sheets) {
        this.sheets = sheets;
    }

    public List<CardPayment> findAll() throws IOException {
        List<CardPayment> payments = new ArrayList<>();
        List<List<Object>> rows = sheets.read("Card Payments!A2:H");
        for (int index = 0; index < rows.size(); index++) {
            List<Object> row = rows.get(index);
            if (!row.isEmpty()) {
                payments.add(mapRow(row));
            }
        }
        return payments;
    }

    public Optional<CardPayment> findById(UUID id) throws IOException {
        for (List<Object> row : sheets.read("Card Payments!A2:H")) {
            if (!row.isEmpty() && id.toString().equals(String.valueOf(row.get(0)))) {
                return Optional.of(mapRow(row));
            }
        }
        return Optional.empty();
    }

    public List<CardPayment> findPair(UUID cardId, YearMonth month) throws IOException {
        return findAll().stream()
                .filter(payment -> payment.cardId().equals(cardId)
                        && payment.month().equals(month))
                .toList();
    }

    public void create(CardPayment payment) throws IOException {
        sheets.append("Card Payments!A:H", List.of(toRow(payment)));
    }

    public boolean update(UUID id, CardPayment payment) throws IOException {
        return sheets.updateById("Card Payments!A2:H", 0, id.toString(), toRow(payment));
    }

    public boolean delete(UUID id) throws IOException {
        return sheets.deleteById("Card Payments!A2:H", 0, id.toString(), 3);
    }

    public void updatePair(UUID cardId, YearMonth month,
            java.math.BigDecimal billAmount, String status) throws IOException {
        for (CardPayment payment : findPair(cardId, month)) {
            update(payment.id(), new CardPayment(
                    payment.id(), payment.cardId(), payment.month(), billAmount,
                    payment.amountPaid(), status, payment.paymentDate(), payment.notes()));
        }
    }

    private CardPayment mapRow(List<Object> row) {
        return new CardPayment(
                UUID.fromString(String.valueOf(row.get(0))),
                UUID.fromString(String.valueOf(row.get(1))),
                YearMonth.parse(String.valueOf(row.get(2))),
                new java.math.BigDecimal(String.valueOf(row.get(3))),
                new java.math.BigDecimal(String.valueOf(row.get(4))),
                String.valueOf(row.get(5)),
                row.size() > 6 && row.get(6) != null && !String.valueOf(row.get(6)).isBlank()
                        ? LocalDate.parse(String.valueOf(row.get(6)))
                        : null,
                row.size() > 7 ? String.valueOf(row.get(7)) : null);
    }

    private List<Object> toRow(CardPayment payment) {
        return List.of(
                payment.id().toString(),
                payment.cardId().toString(),
                payment.month().toString(),
                payment.billAmount().toPlainString(),
                payment.amountPaid().toPlainString(),
                payment.status(),
                payment.paymentDate() == null ? "" : payment.paymentDate().toString(),
                payment.notes() == null ? "" : payment.notes());
    }
}
