package com.loantracker.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.loantracker.dto.PaymentRequest;
import com.loantracker.dto.PaymentResponse;
import com.loantracker.exception.ApiException;
import com.loantracker.model.Loan;
import com.loantracker.model.Payment;
import com.loantracker.repository.LoanRepository;
import com.loantracker.repository.PaymentRepository;

@Service
@Lazy
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final LoanRepository loanRepository;

    public PaymentService(PaymentRepository paymentRepository, LoanRepository loanRepository) {
        this.paymentRepository = paymentRepository;
        this.loanRepository = loanRepository;
    }

    public List<PaymentResponse> list(UUID loanId, YearMonth month) throws IOException {
        return paymentRepository.findAll().stream()
                .filter(payment -> loanId == null || payment.loanId().equals(loanId))
                .filter(payment -> month == null || payment.month().equals(month))
                .map(this::toResponse)
                .toList();
    }

    public PaymentResponse get(UUID id) throws IOException {
        return paymentRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payment not found."));
    }

    public PaymentResponse create(PaymentRequest request) throws IOException {
        validateAmountAndDate(request.amountPaid(), request.paymentDate());

        java.util.Optional<Payment> existing = paymentRepository.findById(request.id());
        if (existing.isPresent()) {
            Payment payment = existing.get();
            boolean sameData = payment.loanId().equals(request.loanId())
                    && payment.month().equals(request.month())
                    && payment.amountPaid().compareTo(request.amountPaid()) == 0
                    && java.util.Objects.equals(payment.paymentDate(), request.paymentDate())
                    && java.util.Objects.equals(payment.notes(), request.notes())
                    && (request.emiDue() == null
                            || payment.emiDue().compareTo(request.emiDue()) == 0);
            if (!sameData) {
                throw new ApiException(HttpStatus.CONFLICT,
                        "Same Payment ID was already used with different data.");
            }
            return toResponse(payment);
        }

        Loan loan = loanRepository.findById(request.loanId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Loan not found."));
        validateSchedule(loan, request.month());

        List<Payment> pair = paymentRepository.findPair(request.loanId(), request.month());
        BigDecimal due = resolveDue(pair, loan, request.emiDue());
        validateStoredPair(pair, due);

        BigDecimal existingPaid = pair.stream()
                .map(Payment::amountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = due.subtract(existingPaid);
        if (request.amountPaid().compareTo(remaining) > 0) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Payment would exceed the remaining EMI amount. Remaining: " + remaining);
        }

        BigDecimal totalPaid = existingPaid.add(request.amountPaid());
        String status = status(due, totalPaid);
        Payment payment = new Payment(
                request.id(), request.loanId(), request.month(), due,
                request.amountPaid(), status, request.paymentDate(), request.notes());
        paymentRepository.create(payment);
        paymentRepository.updatePair(request.loanId(), request.month(), due, status);
        return toResponse(payment);
    }

    public PaymentResponse update(UUID id, PaymentRequest request) throws IOException {
        validateAmountAndDate(request.amountPaid(), request.paymentDate());
        Payment existing = paymentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payment not found."));
        if (!existing.id().equals(request.id())) {
            throw new ApiException(HttpStatus.CONFLICT, "Payment ID cannot be changed.");
        }
        if (!existing.loanId().equals(request.loanId())
                || !existing.month().equals(request.month())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Editing cannot move a payment to a different loan or month.");
        }

        Loan loan = loanRepository.findById(request.loanId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Loan not found."));
        validateSchedule(loan, request.month());

        List<Payment> pair = paymentRepository.findPair(request.loanId(), request.month());
        BigDecimal due = resolveDue(pair, loan, request.emiDue());
        validateStoredPair(pair, due);

        BigDecimal existingPaid = pair.stream()
                .filter(payment -> !payment.id().equals(id))
                .map(Payment::amountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = due.subtract(existingPaid);
        if (request.amountPaid().compareTo(remaining) > 0) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Payment would exceed the remaining EMI amount. Remaining: " + remaining);
        }

        BigDecimal totalPaid = existingPaid.add(request.amountPaid());
        String status = status(due, totalPaid);
        Payment updated = new Payment(
                id, request.loanId(), request.month(), due,
                request.amountPaid(), status, request.paymentDate(), request.notes());
        if (!paymentRepository.update(id, updated)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Payment not found.");
        }
        paymentRepository.updatePair(request.loanId(), request.month(), due, status);
        return toResponse(updated);
    }

    public void delete(UUID id) throws IOException {
        Payment existing = paymentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payment not found."));
        if (!paymentRepository.delete(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Payment not found.");
        }
        List<Payment> remaining = paymentRepository.findPair(existing.loanId(), existing.month());
        BigDecimal total = remaining.stream()
                .map(Payment::amountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        String status = status(existing.emiDue(), total);
        paymentRepository.updatePair(existing.loanId(), existing.month(), existing.emiDue(), status);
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

    private void validateSchedule(Loan loan, YearMonth month) {
        YearMonth start = YearMonth.from(loan.startDate());
        YearMonth end = YearMonth.from(loan.endDate());
        if (month.isBefore(start) || month.isAfter(end)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Payment month is outside the loan schedule.");
        }
    }

    private BigDecimal resolveDue(List<Payment> pair, Loan loan, BigDecimal requestedDue) {
        if (!pair.isEmpty()) {
            return pair.get(0).emiDue();
        }
        if (requestedDue != null) {
            if (requestedDue.signum() < 0) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "EMI Due cannot be negative.");
            }
            return requestedDue;
        }
        return loan.monthlyEmi();
    }

    private void validateStoredPair(List<Payment> pair, BigDecimal due) {
        if (!pair.isEmpty()) {
            boolean disagreement = pair.stream()
                    .anyMatch(payment -> payment.emiDue().compareTo(due) != 0);
            if (disagreement) {
                throw new ApiException(HttpStatus.CONFLICT,
                        "Stored EMI Due values disagree for this loan and month.");
            }
        }
    }

    private String status(BigDecimal due, BigDecimal paid) {
        if (due.signum() == 0 || paid.compareTo(due) >= 0) {
            return "PAID";
        }
        if (paid.signum() == 0) {
            return "UNPAID";
        }
        return "PARTIAL";
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.id(), payment.loanId(), payment.month(), payment.emiDue(),
                payment.amountPaid(), payment.status(), payment.paymentDate(), payment.notes());
    }

}
