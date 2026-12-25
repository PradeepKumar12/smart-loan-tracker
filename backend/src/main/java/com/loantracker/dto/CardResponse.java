package com.loantracker.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CardResponse(
        UUID id,
        String cardName,
        String bank,
        BigDecimal creditLimit,
        int statementDate,
        int dueDate) {
}
