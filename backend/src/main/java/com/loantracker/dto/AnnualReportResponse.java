package com.loantracker.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record AnnualReportResponse(
        int fy,
        String fyLabel,
        YearMonth startMonth,
        YearMonth endMonth,
        BigDecimal annualEmiDue,
        BigDecimal annualPaid,
        BigDecimal annualUnpaid,
        List<AnnualMonthSummary> months) {

    public record AnnualMonthSummary(
            YearMonth month,
            BigDecimal emiDue,
            BigDecimal loanPaid,
            BigDecimal cardPaid,
            BigDecimal unpaidEmi,
            String emiStatus,
            String cardStatus) {
    }
}
