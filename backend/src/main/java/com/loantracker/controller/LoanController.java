package com.loantracker.controller;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.context.annotation.Lazy;

import com.loantracker.dto.LoanRequest;
import com.loantracker.dto.LoanResponse;
import com.loantracker.service.LoanService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/loans")
@Lazy
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    public List<LoanResponse> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String bank,
            @RequestParam(required = false) String status) throws IOException {
        return loanService.list(search, bank, status);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponse create(@Valid @RequestBody LoanRequest request) throws IOException {
        return loanService.create(request);
    }

    @GetMapping("/{id}")
    public LoanResponse get(@PathVariable UUID id) throws IOException {
        return loanService.get(id);
    }

    @PutMapping("/{id}")
    public LoanResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody LoanRequest request) throws IOException {
        return loanService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) throws IOException {
        loanService.delete(id);
    }
}
