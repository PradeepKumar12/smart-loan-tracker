package com.loantracker.model;

import java.math.BigDecimal;
import java.util.UUID;

public record CreditCard(
        UUID id,
        String cardName,
        String bank,
        BigDecimal creditLimit,
        int statementDate,
        int dueDate) {
}
