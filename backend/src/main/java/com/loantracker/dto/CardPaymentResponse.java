package com.loantracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

public record CardPaymentResponse(
        UUID id,
        UUID cardId,
        YearMonth month,
        BigDecimal billAmount,
        BigDecimal amountPaid,
        String status,
        LocalDate paymentDate,
        String notes) {
}
