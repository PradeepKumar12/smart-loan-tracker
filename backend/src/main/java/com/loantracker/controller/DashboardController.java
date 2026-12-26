package com.loantracker.controller;

import java.io.IOException;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.loantracker.dto.DashboardResponse;
import com.loantracker.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
@Lazy
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardResponse dashboard(
            @RequestParam(required = false) YearMonth month) throws IOException {
        YearMonth selectedMonth = month == null
                ? YearMonth.from(ZonedDateTime.now(ZoneId.of("Asia/Kolkata")))
                : month;
        return dashboardService.dashboard(selectedMonth);
    }
}
