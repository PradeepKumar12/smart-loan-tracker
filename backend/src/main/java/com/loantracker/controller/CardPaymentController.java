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

import com.loantracker.dto.CardPaymentRequest;
import com.loantracker.dto.CardPaymentResponse;
import com.loantracker.exception.ApiException;
import com.loantracker.service.CardPaymentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/card-payments")
@Lazy
public class CardPaymentController {

    private final CardPaymentService paymentService;

    public CardPaymentController(CardPaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public List<CardPaymentResponse> list(
            @RequestParam(required = false) UUID cardId,
            @RequestParam(required = false) YearMonth month) throws IOException {
        return paymentService.list(cardId, month);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CardPaymentResponse create(
            @Valid @RequestBody CardPaymentRequest request) throws IOException {
        return paymentService.create(request);
    }

    @GetMapping("/{id}")
    public CardPaymentResponse get(@PathVariable UUID id) throws IOException {
        return paymentService.get(id);
    }

    @PutMapping("/{id}")
    public CardPaymentResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody CardPaymentRequest request) throws IOException {
        if (!id.equals(request.id())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Payment ID in path and body must match.");
        }
        return paymentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) throws IOException {
        paymentService.delete(id);
    }
}
