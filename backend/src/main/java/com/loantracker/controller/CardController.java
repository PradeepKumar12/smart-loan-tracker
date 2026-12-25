package com.loantracker.controller;

import java.io.IOException;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.loantracker.dto.CardRequest;
import com.loantracker.dto.CardResponse;
import com.loantracker.service.CardService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cards")
@Lazy
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public List<CardResponse> list() throws IOException {
        return cardService.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CardResponse create(@Valid @RequestBody CardRequest request) throws IOException {
        return cardService.create(request);
    }

    @GetMapping("/{id}")
    public CardResponse get(@PathVariable UUID id) throws IOException {
        return cardService.get(id);
    }

    @PutMapping("/{id}")
    public CardResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody CardRequest request) throws IOException {
        return cardService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) throws IOException {
        cardService.delete(id);
    }
}
