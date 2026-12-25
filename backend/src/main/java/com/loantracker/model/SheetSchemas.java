package com.loantracker.model;

import java.util.List;

public final class SheetSchemas {

    public static final String LOANS = "Loans";
    public static final String PAYMENTS = "Payments";
    public static final String CARDS = "Cards";
    public static final String CARD_PAYMENTS = "Card Payments";

    public static final List<String> LOAN_HEADERS = List.of(
            "Loan ID", "Loan Name", "Bank", "Total Amount", "Monthly EMI",
            "Start Date", "End Date", "Interest Rate", "Loan Type", "Status");
    public static final List<String> PAYMENT_HEADERS = List.of(
            "Payment ID", "Loan ID", "Month", "EMI Due", "Amount Paid",
            "Status", "Payment Date", "Notes");
    public static final List<String> CARD_HEADERS = List.of(
            "Card ID", "Card Name", "Bank", "Credit Limit",
            "Statement Date", "Due Date");
    public static final List<String> CARD_PAYMENT_HEADERS = List.of(
            "Payment ID", "Card ID", "Month", "Bill Amount", "Amount Paid",
            "Status", "Payment Date", "Notes");

    private SheetSchemas() {
    }
}
