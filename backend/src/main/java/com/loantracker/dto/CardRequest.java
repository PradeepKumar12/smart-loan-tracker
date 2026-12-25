package com.loantracker.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CardRequest(
        @NotBlank String cardName,
        @NotBlank String bank,
        @NotNull @DecimalMin("0.00") BigDecimal creditLimit,
        @Min(1) @Max(31) int statementDate,
        @Min(1) @Max(31) int dueDate) {
}
