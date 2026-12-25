package com.loantracker.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.loantracker.exception.SheetRowException;

class SheetRowMapperTests {

    @Test
    void formulaLikeInputIsNeutralized() {
        assertEquals("'=SUM(A1:A2)", SheetRowMapper.neutralizeFormulaLikeText("=SUM(A1:A2)"));
        assertEquals("'@name", SheetRowMapper.neutralizeFormulaLikeText("@name"));
        assertEquals("'+123", SheetRowMapper.neutralizeFormulaLikeText("+123"));
    }

    @Test
    void malformedLoanRowReportsTabAndRowNumber() {
        List<Object> shortRow = List.of("bad-id");

        SheetRowException exception = assertThrows(
                SheetRowException.class,
                () -> SheetRowMapper.toLoan(shortRow, 7));

        assertEquals("Loans", exception.getTab());
        assertEquals(7, exception.getRowNumber());
    }

    @Test
    void validPaymentUsesIsoMonthAndBlankPaymentDate() {
        var payment = SheetRowMapper.toPayment(List.of(
                "123e4567-e89b-12d3-a456-426614174000",
                "123e4567-e89b-12d3-a456-426614174001",
                "2026-12", "10000", "2500", "PARTIAL", "", "Second payment"),
                4);

        assertEquals("2026-12", payment.month().toString());
        assertEquals(null, payment.paymentDate());
    }
}
