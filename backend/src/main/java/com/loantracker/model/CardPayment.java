package com.loantracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

public record CardPayment(
        UUID id,
        UUID cardId,
        YearMonth month,
        BigDecimal billAmount,
        BigDecimal amountPaid,
        String status,
        LocalDate paymentDate,
        String notes) {
}
