package com.loantracker.repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;

import com.loantracker.dto.SheetRowMapper;
import com.loantracker.model.Payment;

@Repository
@Lazy
public class PaymentRepository {

    private final GoogleSheetsRepository sheets;

    public PaymentRepository(GoogleSheetsRepository sheets) {
        this.sheets = sheets;
    }

    public List<Payment> findAll() throws IOException {
        return mapRows(sheets.read("Payments!A2:H"));
    }

    public List<Payment> findByLoan(UUID loanId) throws IOException {
        return findAll().stream()
                .filter(payment -> payment.loanId().equals(loanId))
                .toList();
    }

    public Optional<Payment> findById(UUID id) throws IOException {
        for (List<Object> row : sheets.read("Payments!A2:H")) {
            if (!row.isEmpty()
                    && row.size() > 1
                    && id.toString().equals(String.valueOf(row.get(0)))) {
                return Optional.of(SheetRowMapper.toPayment(row, 0));
            }
        }
        return Optional.empty();
    }

    public List<Payment> findPair(UUID loanId, java.time.YearMonth month) throws IOException {
        return findAll().stream()
                .filter(payment -> payment.loanId().equals(loanId)
                        && payment.month().equals(month))
                .toList();
    }

    public void create(Payment payment) throws IOException {
        sheets.append("Payments!A:H", List.of(toRow(payment)));
    }

    public boolean update(UUID id, Payment payment) throws IOException {
        return sheets.updateById("Payments!A2:H", 0, id.toString(), toRow(payment));
    }

    public boolean delete(UUID id) throws IOException {
        return sheets.deleteById("Payments!A2:H", 0, id.toString(), 1);
    }

    public void updatePair(UUID loanId, java.time.YearMonth month,
            java.math.BigDecimal emiDue, String status) throws IOException {
        List<Payment> pair = findPair(loanId, month);
        for (Payment payment : pair) {
            Payment updated = new Payment(
                    payment.id(), payment.loanId(), payment.month(), emiDue,
                    payment.amountPaid(), status, payment.paymentDate(), payment.notes());
            update(payment.id(), updated);
        }
    }

    private List<Payment> mapRows(List<List<Object>> rows) {
        List<Payment> payments = new ArrayList<>();
        for (int index = 0; index < rows.size(); index++) {
            if (!rows.get(index).isEmpty()) {
                payments.add(SheetRowMapper.toPayment(rows.get(index), index + 2));
            }
        }
        return payments;
    }

    private List<Object> toRow(Payment payment) {
        return List.of(
                payment.id().toString(),
                payment.loanId().toString(),
                payment.month().toString(),
                payment.emiDue().toPlainString(),
                payment.amountPaid().toPlainString(),
                payment.status(),
                payment.paymentDate() == null ? "" : payment.paymentDate().toString(),
                payment.notes() == null ? "" : payment.notes());
    }
}
