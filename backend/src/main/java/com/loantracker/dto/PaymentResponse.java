package com.loantracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID loanId,
        YearMonth month,
        BigDecimal emiDue,
        BigDecimal amountPaid,
        String status,
        LocalDate paymentDate,
        String notes) {
}
