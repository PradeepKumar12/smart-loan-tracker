package com.loantracker.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.loantracker.dto.AnnualReportResponse;
import com.loantracker.model.CardPayment;
import com.loantracker.model.Loan;
import com.loantracker.model.Payment;
import com.loantracker.repository.CardPaymentRepository;
import com.loantracker.repository.LoanRepository;
import com.loantracker.repository.PaymentRepository;

@Service
@Lazy
public class AnnualReportService {

    private final LoanRepository loanRepository;
    private final PaymentRepository paymentRepository;
    private final CardPaymentRepository cardPaymentRepository;
    private final YearMonth trackingStartMonth;

    public AnnualReportService(
            LoanRepository loanRepository,
            PaymentRepository paymentRepository,
            CardPaymentRepository cardPaymentRepository,
            @Value("${APP_TRACKING_START_MONTH:}") String trackingStartMonth) {
        this.loanRepository = loanRepository;
        this.paymentRepository = paymentRepository;
        this.cardPaymentRepository = cardPaymentRepository;
        this.trackingStartMonth = trackingStartMonth == null
                || trackingStartMonth.isBlank()
                ? null
                : YearMonth.parse(trackingStartMonth);
    }

    public AnnualReportResponse report(
            int fy,
            UUID loanId,
            String bank) throws IOException {
        YearMonth start = YearMonth.of(fy, 4);
        YearMonth end = YearMonth.of(fy + 1, 3);
        YearMonth currentMonth = YearMonth.from(
                ZonedDateTime.now(ZoneId.of("Asia/Kolkata")));

        List<Loan> loans = loanRepository.findAll().stream()
                .filter(loan -> loanId == null || loan.id().equals(loanId))
                .filter(loan -> bank == null || bank.isBlank()
                        || loan.bank().equalsIgnoreCase(bank.trim()))
                .toList();
        List<Payment> loanPayments = paymentRepository.findAll().stream()
                .filter(payment -> loanId == null || payment.loanId().equals(loanId))
                .filter(payment -> loans.stream()
                        .anyMatch(loan -> loan.id().equals(payment.loanId())))
                .toList();
        List<CardPayment> cardPayments = cardPaymentRepository.findAll();

        List<AnnualReportResponse.AnnualMonthSummary> months = new ArrayList<>();
        BigDecimal annualEmiDue = BigDecimal.ZERO;
        BigDecimal annualPaid = BigDecimal.ZERO;
        BigDecimal annualUnpaid = BigDecimal.ZERO;

        YearMonth cursor = start;
        while (!cursor.isAfter(end)) {
            BigDecimal emiDue = BigDecimal.ZERO;
            BigDecimal loanPaid = BigDecimal.ZERO;
            BigDecimal unpaidEmi = BigDecimal.ZERO;
            String emiStatus = "Not tracked";
            boolean hasTrackedObligation = false;
            YearMonth obligationMonth = cursor;

            for (Loan loan : loans) {
                YearMonth loanStart = YearMonth.from(loan.startDate());
                YearMonth loanEnd = YearMonth.from(loan.endDate());
                if (cursor.isBefore(loanStart) || cursor.isAfter(loanEnd)) {
                    continue;
                }

                hasTrackedObligation = trackingStartMonth == null
                        || !cursor.isBefore(trackingStartMonth);
                List<Payment> pair = loanPayments.stream()
                        .filter(payment -> payment.loanId().equals(loan.id())
                                && payment.month().equals(obligationMonth))
                        .toList();
                BigDecimal due = pair.isEmpty()
                        ? loan.monthlyEmi()
                        : pair.get(0).emiDue();
                BigDecimal paid = pair.stream()
                        .map(Payment::amountPaid)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                emiDue = emiDue.add(due);
                loanPaid = loanPaid.add(paid);

                if (obligationMonth.isBefore(trackingStartMonth == null
                        ? loanStart
                        : trackingStartMonth) && pair.isEmpty()) {
                    continue;
                }
                if (!obligationMonth.isAfter(currentMonth) && due.signum() > 0) {
                    unpaidEmi = unpaidEmi.add(due.subtract(paid).max(BigDecimal.ZERO));
                }
            }

            if (cursor.isAfter(currentMonth)) {
                emiStatus = emiDue.signum() == 0 ? "No obligation" : "Scheduled";
            } else if (!hasTrackedObligation && emiDue.signum() > 0) {
                emiStatus = "Not tracked";
                unpaidEmi = BigDecimal.ZERO;
            } else if (emiDue.signum() == 0) {
                emiStatus = "No obligation";
            } else if (loanPaid.compareTo(emiDue) >= 0) {
                emiStatus = "PAID";
            } else if (loanPaid.signum() == 0) {
                emiStatus = "UNPAID";
            } else {
                emiStatus = "PARTIAL";
            }

            BigDecimal cardPaid = cardPayments.stream()
                    .filter(payment -> payment.month().equals(obligationMonth))
                    .map(CardPayment::amountPaid)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal cardBill = cardPayments.stream()
                    .filter(payment -> payment.month().equals(obligationMonth))
                    .map(CardPayment::billAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            String cardStatus = cardBill.signum() == 0
                    ? "No bill"
                    : cardPaid.compareTo(cardBill) >= 0 ? "PAID"
                    : cardPaid.signum() == 0 ? "UNPAID" : "PARTIAL";

            months.add(new AnnualReportResponse.AnnualMonthSummary(
                    cursor,
                    emiDue,
                    loanPaid,
                    cardPaid,
                    unpaidEmi,
                    emiStatus,
                    cursor.isAfter(currentMonth) ? "Scheduled" : cardStatus));

            annualEmiDue = annualEmiDue.add(emiDue);
            annualPaid = annualPaid.add(loanPaid).add(cardPaid);
            annualUnpaid = annualUnpaid.add(unpaidEmi);
            cursor = cursor.plusMonths(1);
        }

        return new AnnualReportResponse(
                fy,
                "FY " + fy + "-" + String.valueOf(fy + 1).substring(2),
                start,
                end,
                annualEmiDue,
                annualPaid,
                annualUnpaid,
                months);
    }
}
