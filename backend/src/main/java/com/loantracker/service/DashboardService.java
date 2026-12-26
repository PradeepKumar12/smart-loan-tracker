package com.loantracker.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.loantracker.dto.DashboardResponse;
import com.loantracker.model.CardPayment;
import com.loantracker.model.CreditCard;
import com.loantracker.model.Loan;
import com.loantracker.model.Payment;
import com.loantracker.repository.CardPaymentRepository;
import com.loantracker.repository.CardRepository;
import com.loantracker.repository.LoanRepository;
import com.loantracker.repository.PaymentRepository;

@Service
@Lazy
public class DashboardService {

    private final LoanRepository loanRepository;
    private final PaymentRepository paymentRepository;
    private final CardRepository cardRepository;
    private final CardPaymentRepository cardPaymentRepository;
    private final YearMonth trackingStartMonth;

    public DashboardService(
            LoanRepository loanRepository,
            PaymentRepository paymentRepository,
            CardRepository cardRepository,
            CardPaymentRepository cardPaymentRepository,
            @Value("${APP_TRACKING_START_MONTH:}") String trackingStartMonth) {
        this.loanRepository = loanRepository;
        this.paymentRepository = paymentRepository;
        this.cardRepository = cardRepository;
        this.cardPaymentRepository = cardPaymentRepository;
        this.trackingStartMonth = trackingStartMonth == null
                || trackingStartMonth.isBlank()
                ? null
                : YearMonth.parse(trackingStartMonth);
    }

    public DashboardResponse dashboard(YearMonth month) throws IOException {
        List<Loan> loans = loanRepository.findAll();
        List<Payment> loanPayments = paymentRepository.findAll();
        List<CreditCard> cards = cardRepository.findAll();
        List<CardPayment> cardPayments = cardPaymentRepository.findAll();

        BigDecimal originalActive = loans.stream()
                .filter(loan -> "ACTIVE".equalsIgnoreCase(loan.status()))
                .map(Loan::totalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal emiDue = BigDecimal.ZERO;
        BigDecimal emiPaid = BigDecimal.ZERO;
        BigDecimal unpaidEmi = BigDecimal.ZERO;

        for (Loan loan : loans) {
            if (!isLoanObligationMonth(loan, month)) {
                continue;
            }
            List<Payment> pair = loanPayments.stream()
                    .filter(payment -> payment.loanId().equals(loan.id())
                            && payment.month().equals(month))
                    .toList();
            BigDecimal due = pair.isEmpty()
                    ? loan.monthlyEmi()
                    : pair.get(0).emiDue();
            BigDecimal paid = pair.stream()
                    .map(Payment::amountPaid)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            emiDue = emiDue.add(due);
            emiPaid = emiPaid.add(paid);
        }

        for (Loan loan : loans) {
            YearMonth start = YearMonth.from(loan.startDate());
            YearMonth end = YearMonth.from(loan.endDate());
            if (month.isBefore(start)) {
                continue;
            }
            YearMonth cursor = start.isBefore(trackingStartMonth == null
                    ? start
                    : trackingStartMonth) ? (trackingStartMonth == null ? start : trackingStartMonth) : start;
            if (cursor.isAfter(month) || cursor.isAfter(end)) {
                continue;
            }
            while (!cursor.isAfter(month) && !cursor.isAfter(end)) {
                YearMonth obligationMonth = cursor;
                List<Payment> pair = loanPayments.stream()
                        .filter(payment -> payment.loanId().equals(loan.id())
                                && payment.month().equals(obligationMonth))
                        .toList();
                if (!pair.isEmpty() || trackingStartMonth == null
                        || !obligationMonth.isBefore(trackingStartMonth)) {
                    BigDecimal due = pair.isEmpty()
                            ? loan.monthlyEmi()
                            : pair.get(0).emiDue();
                    BigDecimal paid = pair.stream()
                            .map(Payment::amountPaid)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    unpaidEmi = unpaidEmi.add(due.subtract(paid).max(BigDecimal.ZERO));
                }
                cursor = cursor.plusMonths(1);
            }
        }

        BigDecimal cardBills = BigDecimal.ZERO;
        BigDecimal cardPaid = BigDecimal.ZERO;
        BigDecimal cardOutstanding = BigDecimal.ZERO;

        for (CardPayment payment : cardPayments) {
            if (payment.month().equals(month)) {
                List<CardPayment> pair = cardPayments.stream()
                        .filter(candidate -> candidate.cardId().equals(payment.cardId())
                                && candidate.month().equals(payment.month()))
                        .toList();
                if (payment.equals(pair.get(0))) {
                    cardBills = cardBills.add(payment.billAmount());
                }
            }
            if (!payment.month().isAfter(month)) {
                List<CardPayment> pair = cardPayments.stream()
                        .filter(candidate -> candidate.cardId().equals(payment.cardId())
                                && candidate.month().equals(payment.month()))
                        .toList();
                if (payment.equals(pair.get(0))) {
                    BigDecimal paid = pair.stream()
                            .map(CardPayment::amountPaid)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    cardOutstanding = cardOutstanding.add(
                            payment.billAmount().subtract(paid).max(BigDecimal.ZERO));
                }
            }
            if (payment.month().equals(month)) {
                cardPaid = cardPaid.add(payment.amountPaid());
            }
        }

        BigDecimal monthlyDue = emiDue.subtract(emiPaid).max(BigDecimal.ZERO)
                .add(cardBills.subtract(cardPaid).max(BigDecimal.ZERO));

        List<Map<String, Object>> emiChart = new ArrayList<>();
        List<Map<String, Object>> cardChart = new ArrayList<>();
        List<Map<String, Object>> yearlyChart = new ArrayList<>();
        List<Map<String, Object>> loanDistribution = new ArrayList<>();
        for (int index = 11; index >= 0; index--) {
            YearMonth chartMonth = month.minusMonths(index);
            BigDecimal chartEmiDue = chartLoanDue(loans, loanPayments, chartMonth);
            BigDecimal chartEmiPaid = chartLoanPaid(loanPayments, chartMonth);
            BigDecimal chartCardBill = chartCardBill(cardPayments, chartMonth);
            BigDecimal chartCardPaid = chartCardPaid(cardPayments, chartMonth);
            Map<String, Object> emi = new LinkedHashMap<>();
            emi.put("month", chartMonth.toString());
            emi.put("due", chartEmiDue);
            emi.put("paid", chartEmiPaid);
            emiChart.add(emi);
            Map<String, Object> card = new LinkedHashMap<>();
            card.put("month", chartMonth.toString());
            card.put("bill", chartCardBill);
            card.put("paid", chartCardPaid);
            cardChart.add(card);
            Map<String, Object> yearly = new LinkedHashMap<>();
            yearly.put("month", chartMonth.toString());
            yearly.put("loanPaid", chartEmiPaid);
            yearly.put("cardPaid", chartCardPaid);
            yearlyChart.add(yearly);
        }

        for (Loan loan : loans) {
            BigDecimal paid = loanPayments.stream()
                    .filter(payment -> payment.loanId().equals(loan.id()))
                    .map(Payment::amountPaid)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Map<String, Object> distribution = new LinkedHashMap<>();
            distribution.put("loanName", loan.loanName());
            distribution.put("paid", paid);
            loanDistribution.add(distribution);
        }

        List<Map<String, Object>> activeLoanTable = loans.stream()
                .filter(loan -> "ACTIVE".equalsIgnoreCase(loan.status()))
                .map(loan -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", loan.id().toString());
                    row.put("name", loan.loanName());
                    row.put("bank", loan.bank());
                    row.put("totalAmount", loan.totalAmount());
                    row.put("monthlyEmi", loan.monthlyEmi());
                    row.put("status", loan.status());
                    return row;
                })
                .toList();

        List<Map<String, Object>> recentTable = new ArrayList<>();
        for (Payment payment : loanPayments) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", payment.id().toString());
            row.put("type", "EMI");
            row.put("month", payment.month().toString());
            row.put("amount", payment.amountPaid());
            row.put("date", payment.paymentDate());
            recentTable.add(row);
        }
        for (CardPayment payment : cardPayments) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", payment.id().toString());
            row.put("type", "CARD");
            row.put("month", payment.month().toString());
            row.put("amount", payment.amountPaid());
            row.put("date", payment.paymentDate());
            recentTable.add(row);
        }
        recentTable.sort(Comparator.comparing(
                row -> String.valueOf(row.get("date") == null ? "" : row.get("date")),
                Comparator.reverseOrder()));
        if (recentTable.size() > 10) {
            recentTable = new ArrayList<>(recentTable.subList(0, 10));
        }

        List<Map<String, Object>> upcomingTable = new ArrayList<>();
        for (Loan loan : loans) {
            if (!isLoanObligationMonth(loan, month)) {
                continue;
            }
            List<Payment> pair = loanPayments.stream()
                    .filter(payment -> payment.loanId().equals(loan.id())
                            && payment.month().equals(month))
                    .toList();
            BigDecimal due = pair.isEmpty()
                    ? loan.monthlyEmi()
                    : pair.get(0).emiDue();
            BigDecimal paid = pair.stream()
                    .map(Payment::amountPaid)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("loanName", loan.loanName());
            row.put("bank", loan.bank());
            row.put("month", month.toString());
            row.put("due", due);
            row.put("paid", paid);
            row.put("unpaid", due.subtract(paid).max(BigDecimal.ZERO));
            upcomingTable.add(row);
        }

        List<Map<String, Object>> cardOutstandingTable = new ArrayList<>();
        for (CreditCard card : cards) {
            BigDecimal outstanding = BigDecimal.ZERO;
            for (CardPayment payment : cardPayments) {
                if (!payment.cardId().equals(card.id()) || payment.month().isAfter(month)) {
                    continue;
                }
                List<CardPayment> pair = cardPayments.stream()
                        .filter(candidate -> candidate.cardId().equals(card.id())
                                && candidate.month().equals(payment.month()))
                        .toList();
                if (payment.equals(pair.get(0))) {
                    BigDecimal paid = pair.stream()
                            .map(CardPayment::amountPaid)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    outstanding = outstanding.add(
                            payment.billAmount().subtract(paid).max(BigDecimal.ZERO));
                }
            }
            if (outstanding.signum() > 0) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("cardName", card.cardName());
                row.put("bank", card.bank());
                row.put("outstanding", outstanding);
                cardOutstandingTable.add(row);
            }
        }

        DashboardResponse.DashboardKpis kpis =
                new DashboardResponse.DashboardKpis(
                        originalActive,
                        emiDue,
                        emiPaid,
                        unpaidEmi,
                        cardBills,
                        cardPaid,
                        cardOutstanding,
                        monthlyDue,
                        "Not Available");

        DashboardResponse.DashboardCharts charts =
                new DashboardResponse.DashboardCharts(
                        emiChart,
                        cardChart,
                        yearlyChart,
                        loanDistribution);
        DashboardResponse.DashboardTables tables =
                new DashboardResponse.DashboardTables(
                        activeLoanTable,
                        recentTable,
                        upcomingTable,
                        cardOutstandingTable);
        List<String> labels = List.of(
                "EMI Due includes scheduled and recorded obligations.",
                "Unpaid EMI may include calculated obligations for unrecorded payments.",
                "Card bills include carried-forward unpaid balances.");

        return new DashboardResponse(month, kpis, charts, tables, labels);
    }

    private boolean isLoanObligationMonth(Loan loan, YearMonth month) {
        YearMonth start = YearMonth.from(loan.startDate());
        YearMonth end = YearMonth.from(loan.endDate());
        return !month.isBefore(start) && !month.isAfter(end);
    }

    private BigDecimal chartLoanDue(
            List<Loan> loans,
            List<Payment> payments,
            YearMonth month) {
        BigDecimal due = BigDecimal.ZERO;
        for (Loan loan : loans) {
            if (!isLoanObligationMonth(loan, month)) {
                continue;
            }
            List<Payment> pair = payments.stream()
                    .filter(payment -> payment.loanId().equals(loan.id())
                            && payment.month().equals(month))
                    .toList();
            due = due.add(pair.isEmpty() ? loan.monthlyEmi() : pair.get(0).emiDue());
        }
        return due;
    }

    private BigDecimal chartLoanPaid(
            List<Payment> payments,
            YearMonth month) {
        return payments.stream()
                .filter(payment -> payment.month().equals(month))
                .map(Payment::amountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal chartCardBill(
            List<CardPayment> payments,
            YearMonth month) {
        BigDecimal bill = BigDecimal.ZERO;
        for (CardPayment payment : payments) {
            if (!payment.month().equals(month)) {
                continue;
            }
            List<CardPayment> pair = payments.stream()
                    .filter(candidate -> candidate.cardId().equals(payment.cardId())
                            && candidate.month().equals(payment.month()))
                    .toList();
            if (payment.equals(pair.get(0))) {
                bill = bill.add(payment.billAmount());
            }
        }
        return bill;
    }

    private BigDecimal chartCardPaid(
            List<CardPayment> payments,
            YearMonth month) {
        return payments.stream()
                .filter(payment -> payment.month().equals(month))
                .map(CardPayment::amountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
