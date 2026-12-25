package com.loantracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(
        @NotNull UUID id,
        @NotNull UUID loanId,
        @NotNull YearMonth month,
        BigDecimal emiDue,
        @NotNull @DecimalMin("0.00") BigDecimal amountPaid,
        LocalDate paymentDate,
        String notes) {
}
