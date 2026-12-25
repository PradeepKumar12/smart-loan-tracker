package com.loantracker.service;

import java.io.IOException;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Lazy;

import com.loantracker.dto.LoanRequest;
import com.loantracker.dto.LoanResponse;
import com.loantracker.exception.ApiException;
import com.loantracker.model.Loan;
import com.loantracker.repository.LoanRepository;

@Service
@Lazy
public class LoanService {

    private final LoanRepository repository;

    public LoanService(LoanRepository repository) {
        this.repository = repository;
    }

    public List<LoanResponse> list(String search, String bank, String status) throws IOException {
        String searchTerm = search == null ? "" : search.toLowerCase(Locale.ROOT);
        String bankTerm = bank == null ? "" : bank.toLowerCase(Locale.ROOT);
        String statusTerm = status == null ? "" : status.toUpperCase(Locale.ROOT);

        return repository.findAll().stream()
                .filter(loan -> searchTerm.isBlank()
                        || loan.loanName().toLowerCase(Locale.ROOT).contains(searchTerm)
                        || loan.bank().toLowerCase(Locale.ROOT).contains(searchTerm))
                .filter(loan -> bankTerm.isBlank()
                        || loan.bank().toLowerCase(Locale.ROOT).contains(bankTerm))
                .filter(loan -> statusTerm.isBlank()
                        || loan.status().equalsIgnoreCase(statusTerm))
                .map(this::toResponse)
                .toList();
    }

    public LoanResponse get(UUID id) throws IOException {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Loan not found."));
    }

    public LoanResponse create(LoanRequest request) throws IOException {
        validate(request);
        Loan loan = new Loan(
                UUID.randomUUID(),
                request.loanName().trim(),
                request.bank().trim(),
                request.totalAmount(),
                request.monthlyEmi(),
                request.startDate(),
                request.endDate(),
                request.interestRate(),
                request.loanType().trim(),
                request.status().toUpperCase(Locale.ROOT));
        repository.create(loan);
        return toResponse(loan);
    }

    public LoanResponse update(UUID id, LoanRequest request) throws IOException {
        validate(request);
        Loan existing = repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Loan not found."));

        List<List<Object>> paymentRows = repository.paymentRows(id);
        if (!paymentRows.isEmpty()) {
            for (List<Object> row : paymentRows) {
                if (row.size() > 2) {
                    YearMonth paymentMonth;
                    try {
                        paymentMonth = YearMonth.parse(String.valueOf(row.get(2)));
                    } catch (Exception exception) {
                        throw new ApiException(HttpStatus.CONFLICT,
                                "Existing payment month is malformed.");
                    }
                    YearMonth first = YearMonth.from(request.startDate());
                    YearMonth last = YearMonth.from(request.endDate());
                    if (paymentMonth.isBefore(first) || paymentMonth.isAfter(last)) {
                        throw new ApiException(HttpStatus.CONFLICT,
                                "Date change would leave an existing payment month outside the loan schedule.");
                    }
                }
            }
        }

        Loan updated = new Loan(
                id,
                request.loanName().trim(),
                request.bank().trim(),
                request.totalAmount(),
                request.monthlyEmi(),
                request.startDate(),
                request.endDate(),
                request.interestRate(),
                request.loanType().trim(),
                request.status().toUpperCase(Locale.ROOT));
        if (!repository.update(id, updated)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Loan not found.");
        }
        return toResponse(updated);
    }

    public void delete(UUID id) throws IOException {
        if (!repository.findById(id).isPresent()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Loan not found.");
        }
        if (repository.hasPayments(id)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "A loan with payment records cannot be deleted.");
        }
        if (!repository.delete(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Loan not found.");
        }
    }

    private void validate(LoanRequest request) {
        if (request.totalAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Total Amount must be greater than zero.");
        }
        if (request.monthlyEmi().signum() < 0
                || request.interestRate().signum() < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Monthly EMI and Interest Rate must be non-negative.");
        }
        if (request.endDate().isBefore(request.startDate())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "End Date cannot be before Start Date.");
        }
        if (!List.of("ACTIVE", "COMPLETED", "PRECLOSED")
                .contains(request.status().toUpperCase(Locale.ROOT))) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Status must be ACTIVE, COMPLETED or PRECLOSED.");
        }
        if (!request.status().equalsIgnoreCase("ACTIVE")
                && !request.endDateConfirmed()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "End Date confirmation is required.");
        }
        if (!request.status().equalsIgnoreCase("ACTIVE")) {
            // End Date is the confirmed last EMI date supplied by the caller.
        }
    }

    private LoanResponse toResponse(Loan loan) {
        return new LoanResponse(
                loan.id(), loan.loanName(), loan.bank(), loan.totalAmount(),
                loan.monthlyEmi(), loan.startDate(), loan.endDate(),
                loan.interestRate(), loan.loanType(), loan.status());
    }
}
