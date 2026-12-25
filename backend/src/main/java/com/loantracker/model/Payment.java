package com.loantracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

public record Payment(
        UUID id,
        UUID loanId,
        YearMonth month,
        BigDecimal emiDue,
        BigDecimal amountPaid,
        String status,
        LocalDate paymentDate,
        String notes) {
}
