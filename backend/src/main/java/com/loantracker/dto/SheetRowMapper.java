package com.loantracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.loantracker.exception.SheetRowException;
import com.loantracker.model.CardPayment;
import com.loantracker.model.CreditCard;
import com.loantracker.model.Loan;
import com.loantracker.model.Payment;

public final class SheetRowMapper {

    private SheetRowMapper() {
    }

    public static Loan toLoan(List<Object> row, int rowNumber) {
        requireColumns("Loans", rowNumber, row, 10);
        try {
            return new Loan(
                    uuid(row.get(0), "Loan ID", "Loans", rowNumber),
                    text(row.get(1), "Loan Name", "Loans", rowNumber),
                    text(row.get(2), "Bank", "Loans", rowNumber),
                    decimal(row.get(3), "Total Amount", "Loans", rowNumber),
                    decimal(row.get(4), "Monthly EMI", "Loans", rowNumber),
                    date(row.get(5), "Start Date", "Loans", rowNumber),
                    date(row.get(6), "End Date", "Loans", rowNumber),
                    decimal(row.get(7), "Interest Rate", "Loans", rowNumber),
                    text(row.get(8), "Loan Type", "Loans", rowNumber),
                    text(row.get(9), "Status", "Loans", rowNumber));
        } catch (IllegalArgumentException exception) {
            throw new SheetRowException("Loans", rowNumber, "Malformed loan row.");
        }
    }

    public static Payment toPayment(List<Object> row, int rowNumber) {
        requireColumns("Payments", rowNumber, row, 8);
        try {
            LocalDate paymentDate = row.get(6) == null || String.valueOf(row.get(6)).isBlank()
                    ? null
                    : date(row.get(6), "Payment Date", "Payments", rowNumber);
            return new Payment(
                    uuid(row.get(0), "Payment ID", "Payments", rowNumber),
                    uuid(row.get(1), "Loan ID", "Payments", rowNumber),
                    month(row.get(2), "Month", "Payments", rowNumber),
                    decimal(row.get(3), "EMI Due", "Payments", rowNumber),
                    decimal(row.get(4), "Amount Paid", "Payments", rowNumber),
                    text(row.get(5), "Status", "Payments", rowNumber),
                    paymentDate,
                    row.size() > 7 && row.get(7) != null ? String.valueOf(row.get(7)) : null);
        } catch (IllegalArgumentException exception) {
            throw new SheetRowException("Payments", rowNumber, "Malformed payment row.");
        }
    }

    public static CreditCard toCard(List<Object> row, int rowNumber) {
        requireColumns("Cards", rowNumber, row, 6);
        try {
            return new CreditCard(
                    uuid(row.get(0), "Card ID", "Cards", rowNumber),
                    text(row.get(1), "Card Name", "Cards", rowNumber),
                    text(row.get(2), "Bank", "Cards", rowNumber),
                    decimal(row.get(3), "Credit Limit", "Cards", rowNumber),
                    integer(row.get(4), "Statement Date", "Cards", rowNumber),
                    integer(row.get(5), "Due Date", "Cards", rowNumber));
        } catch (IllegalArgumentException exception) {
            throw new SheetRowException("Cards", rowNumber, "Malformed card row.");
        }
    }

    public static CardPayment toCardPayment(List<Object> row, int rowNumber) {
        requireColumns("Card Payments", rowNumber, row, 8);
        try {
            LocalDate paymentDate = row.get(6) == null || String.valueOf(row.get(6)).isBlank()
                    ? null
                    : date(row.get(6), "Payment Date", "Card Payments", rowNumber);
            return new CardPayment(
                    uuid(row.get(0), "Payment ID", "Card Payments", rowNumber),
                    uuid(row.get(1), "Card ID", "Card Payments", rowNumber),
                    month(row.get(2), "Month", "Card Payments", rowNumber),
                    decimal(row.get(3), "Bill Amount", "Card Payments", rowNumber),
                    decimal(row.get(4), "Amount Paid", "Card Payments", rowNumber),
                    text(row.get(5), "Status", "Card Payments", rowNumber),
                    paymentDate,
                    row.size() > 7 && row.get(7) != null ? String.valueOf(row.get(7)) : null);
        } catch (IllegalArgumentException exception) {
            throw new SheetRowException("Card Payments", rowNumber, "Malformed card payment row.");
        }
    }

    public static String neutralizeFormulaLikeText(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        char first = value.charAt(0);
        if ("=+-@\t\r".indexOf(first) >= 0) {
            return "'" + value;
        }
        return value;
    }

    public static List<Object> neutralizeRow(List<Object> row) {
        List<Object> neutralized = new ArrayList<>(row);
        for (int index = 0; index < neutralized.size(); index++) {
            Object value = neutralized.get(index);
            if (value instanceof String text) {
                neutralized.set(index, neutralizeFormulaLikeText(text));
            }
        }
        return neutralized;
    }

    private static void requireColumns(
            String tab,
            int rowNumber,
            List<Object> row,
            int count) {
        if (row == null || row.size() < count) {
            throw new SheetRowException(tab, rowNumber, "Missing required columns.");
        }
    }

    private static UUID uuid(Object value, String field, String tab, int rowNumber) {
        try {
            return UUID.fromString(text(value, field, tab, rowNumber));
        } catch (IllegalArgumentException exception) {
            throw new SheetRowException(tab, rowNumber, field + " must be a UUID.");
        }
    }

    private static String text(Object value, String field, String tab, int rowNumber) {
        if (value == null || String.valueOf(value).isBlank()) {
            throw new SheetRowException(tab, rowNumber, field + " is required.");
        }
        return String.valueOf(value).trim();
    }

    private static BigDecimal decimal(Object value, String field, String tab, int rowNumber) {
        try {
            BigDecimal number = new BigDecimal(text(value, field, tab, rowNumber));
            return number.setScale(2, java.math.RoundingMode.HALF_UP);
        } catch (NumberFormatException | SheetRowException exception) {
            throw new SheetRowException(tab, rowNumber, field + " must be a decimal.");
        }
    }

    private static LocalDate date(Object value, String field, String tab, int rowNumber) {
        try {
            return LocalDate.parse(text(value, field, tab, rowNumber));
        } catch (DateTimeParseException exception) {
            throw new SheetRowException(tab, rowNumber, field + " must use yyyy-MM-dd.");
        }
    }

    private static YearMonth month(Object value, String field, String tab, int rowNumber) {
        try {
            return YearMonth.parse(text(value, field, tab, rowNumber));
        } catch (DateTimeParseException exception) {
            throw new SheetRowException(tab, rowNumber, field + " must use YYYY-MM.");
        }
    }

    private static int integer(Object value, String field, String tab, int rowNumber) {
        try {
            int parsed = Integer.parseInt(text(value, field, tab, rowNumber));
            if (parsed < 1 || parsed > 31) {
                throw new NumberFormatException();
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new SheetRowException(tab, rowNumber, field + " must be between 1 and 31.");
        }
    }
}
