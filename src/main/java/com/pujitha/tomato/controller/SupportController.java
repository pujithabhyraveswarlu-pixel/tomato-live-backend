package com.pujitha.tomato.controller;

import com.pujitha.tomato.dto.SupportAskRequest;
import com.pujitha.tomato.dto.SupportAskResponse;
import com.pujitha.tomato.service.SupportService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @PostMapping("/ask")
    public ResponseEntity<SupportAskResponse> askQuestion(
            @Valid @RequestBody SupportAskRequest request) {

        SupportAskResponse response =
                supportService.answerQuestion(request);

        return ResponseEntity.ok(response);
    }
}