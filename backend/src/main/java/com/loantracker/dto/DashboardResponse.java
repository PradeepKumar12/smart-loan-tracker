package com.loantracker.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public record DashboardResponse(
        YearMonth month,
        DashboardKpis kpis,
        DashboardCharts charts,
        DashboardTables tables,
        List<String> labels) {

    public record DashboardKpis(
            BigDecimal totalOriginalLoanAmount,
            BigDecimal totalEmiDue,
            BigDecimal totalLoanEmiPaid,
            BigDecimal totalUnpaidEmi,
            BigDecimal totalCreditCardBills,
            BigDecimal totalCreditCardPayments,
            BigDecimal totalCreditCardOutstanding,
            BigDecimal totalMonthlyPaymentDue,
            String outstandingPrincipal) {
    }

    public record DashboardCharts(
            List<Map<String, Object>> emiDueVsPaid,
            List<Map<String, Object>> cardBillsVsPaid,
            List<Map<String, Object>> yearlyPaymentSummary,
            List<Map<String, Object>> loanWisePaymentDistribution) {
    }

    public record DashboardTables(
            List<Map<String, Object>> activeLoans,
            List<Map<String, Object>> recentPayments,
            List<Map<String, Object>> upcomingEmi,
            List<Map<String, Object>> cardOutstanding) {
    }
}
