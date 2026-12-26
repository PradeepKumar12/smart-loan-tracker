package com.loantracker.controller;

import java.io.IOException;
import java.util.UUID;

import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.loantracker.dto.AnnualReportResponse;
import com.loantracker.service.AnnualReportService;

@RestController
@RequestMapping("/api/reports")
@Lazy
public class AnnualReportController {

    private final AnnualReportService annualReportService;

    public AnnualReportController(AnnualReportService annualReportService) {
        this.annualReportService = annualReportService;
    }

    @GetMapping("/annual")
    public AnnualReportResponse annual(
            @RequestParam(defaultValue = "2026") int fy,
            @RequestParam(required = false) UUID loanId,
            @RequestParam(required = false) String bank) throws IOException {
        return annualReportService.report(fy, loanId, bank);
    }
}
