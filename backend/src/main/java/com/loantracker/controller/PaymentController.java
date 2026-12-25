package com.loantracker.controller;

import java.io.IOException;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import org.springframework.context.annotation.Lazy;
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

import com.loantracker.dto.PaymentRequest;
import com.loantracker.dto.PaymentResponse;
import com.loantracker.service.PaymentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payments")
@Lazy
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public List<PaymentResponse> list(
            @RequestParam(required = false) UUID loanId,
            @RequestParam(required = false) YearMonth month) throws IOException {
        return paymentService.list(loanId, month);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse create(@Valid @RequestBody PaymentRequest request) throws IOException {
        return paymentService.create(request);
    }

    @GetMapping("/{id}")
    public PaymentResponse get(@PathVariable UUID id) throws IOException {
        return paymentService.get(id);
    }

    @PutMapping("/{id}")
    public PaymentResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody PaymentRequest request) throws IOException {
        if (!id.equals(request.id())) {
            throw new com.loantracker.exception.ApiException(
                    HttpStatus.CONFLICT, "Payment ID in path and body must match.");
        }
        return paymentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) throws IOException {
        paymentService.delete(id);
    }
}
