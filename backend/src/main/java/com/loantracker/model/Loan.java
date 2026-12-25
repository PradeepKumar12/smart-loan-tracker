package com.loantracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record Loan(
        UUID id,
        String loanName,
        String bank,
        BigDecimal totalAmount,
        BigDecimal monthlyEmi,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal interestRate,
        String loanType,
        String status) {
}
