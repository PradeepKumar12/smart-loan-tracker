package com.loantracker.repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Lazy;

import com.loantracker.dto.SheetRowMapper;
import com.loantracker.model.Loan;

@Repository
@Lazy
public class LoanRepository {

    private final GoogleSheetsRepository sheets;

    public LoanRepository(GoogleSheetsRepository sheets) {
        this.sheets = sheets;
    }

    public List<Loan> findAll() throws IOException {
        List<Loan> loans = new ArrayList<>();
        List<List<Object>> rows = sheets.read("Loans!A2:J");
        for (int index = 0; index < rows.size(); index++) {
            if (!rows.get(index).isEmpty()) {
                loans.add(SheetRowMapper.toLoan(rows.get(index), index + 2));
            }
        }
        return loans;
    }

    public Optional<Loan> findById(UUID id) throws IOException {
        return sheets.findById("Loans!A2:J", 0, id.toString())
                .map(row -> SheetRowMapper.toLoan(row, 0));
    }

    public Loan create(Loan loan) throws IOException {
        List<Object> row = toRow(loan);
        sheets.append("Loans!A:J", List.of(row));
        return loan;
    }

    public boolean update(UUID id, Loan loan) throws IOException {
        return sheets.updateById("Loans!A2:J", 0, id.toString(), toRow(loan));
    }

    public boolean delete(UUID id) throws IOException {
        return sheets.deleteById("Loans!A2:J", 0, id.toString(), 0);
    }

    public boolean hasPayments(UUID loanId) throws IOException {
        List<List<Object>> rows = sheets.read("Payments!A2:H");
        return rows.stream()
                .filter(row -> !row.isEmpty() && row.size() > 1)
                .anyMatch(row -> loanId.toString().equals(String.valueOf(row.get(1))));
    }

    public List<List<Object>> paymentRows(UUID loanId) throws IOException {
        List<List<Object>> result = new ArrayList<>();
        for (List<Object> row : sheets.read("Payments!A2:H")) {
            if (!row.isEmpty() && row.size() > 2
                    && loanId.toString().equals(String.valueOf(row.get(1)))) {
                result.add(row);
            }
        }
        return result;
    }

    private List<Object> toRow(Loan loan) {
        return List.of(
                loan.id().toString(),
                loan.loanName(),
                loan.bank(),
                loan.totalAmount().toPlainString(),
                loan.monthlyEmi().toPlainString(),
                loan.startDate().toString(),
                loan.endDate().toString(),
                loan.interestRate().toPlainString(),
                loan.loanType(),
                loan.status());
    }
}
