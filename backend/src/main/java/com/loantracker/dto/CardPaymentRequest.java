package com.loantracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CardPaymentRequest(
        @NotNull UUID id,
        @NotNull UUID cardId,
        @NotNull YearMonth month,
        BigDecimal billAmount,
        @NotNull @DecimalMin("0.00") BigDecimal amountPaid,
        LocalDate paymentDate,
        String notes) {
}
