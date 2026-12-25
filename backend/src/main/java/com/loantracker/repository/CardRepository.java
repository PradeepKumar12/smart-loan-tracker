package com.loantracker.repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;

import com.loantracker.model.CreditCard;

@Repository
@Lazy
public class CardRepository {

    private final GoogleSheetsRepository sheets;

    public CardRepository(GoogleSheetsRepository sheets) {
        this.sheets = sheets;
    }

    public List<CreditCard> findAll() throws IOException {
        List<CreditCard> cards = new ArrayList<>();
        List<List<Object>> rows = sheets.read("Cards!A2:F");
        for (int index = 0; index < rows.size(); index++) {
            List<Object> row = rows.get(index);
            if (!row.isEmpty()) {
                cards.add(new CreditCard(
                        UUID.fromString(String.valueOf(row.get(0))),
                        String.valueOf(row.get(1)),
                        String.valueOf(row.get(2)),
                        new java.math.BigDecimal(String.valueOf(row.get(3))),
                        Integer.parseInt(String.valueOf(row.get(4))),
                        Integer.parseInt(String.valueOf(row.get(5)))));
            }
        }
        return cards;
    }

    public Optional<CreditCard> findById(UUID id) throws IOException {
        return sheets.findById("Cards!A2:F", 0, id.toString())
                .map(row -> new CreditCard(
                        UUID.fromString(String.valueOf(row.get(0))),
                        String.valueOf(row.get(1)),
                        String.valueOf(row.get(2)),
                        new java.math.BigDecimal(String.valueOf(row.get(3))),
                        Integer.parseInt(String.valueOf(row.get(4))),
                        Integer.parseInt(String.valueOf(row.get(5)))));
    }

    public void create(CreditCard card) throws IOException {
        sheets.append("Cards!A:F", List.of(toRow(card)));
    }

    public boolean update(UUID id, CreditCard card) throws IOException {
        return sheets.updateById("Cards!A2:F", 0, id.toString(), toRow(card));
    }

    public boolean delete(UUID id) throws IOException {
        return sheets.deleteById("Cards!A2:F", 0, id.toString(), 2);
    }

    public boolean hasPayments(UUID cardId) throws IOException {
        for (List<Object> row : sheets.read("Card Payments!A2:H")) {
            if (!row.isEmpty() && row.size() > 1
                    && cardId.toString().equals(String.valueOf(row.get(1)))) {
                return true;
            }
        }
        return false;
    }

    private List<Object> toRow(CreditCard card) {
        return List.of(
                card.id().toString(),
                card.cardName(),
                card.bank(),
                card.creditLimit().toPlainString(),
                card.statementDate(),
                card.dueDate());
    }
}
