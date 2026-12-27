package com.pujitha.tomato.controller;

import com.pujitha.tomato.dto.EvalActorsRequest;
import com.pujitha.tomato.dto.EvalActorsResponse;
import com.pujitha.tomato.service.EvalActorsService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/eval")
public class EvalController {

    private final EvalActorsService evalActorsService;

    @Value("${app.eval.enabled:false}")
    private boolean evalEnabled;

    public EvalController(EvalActorsService evalActorsService) {
        this.evalActorsService = evalActorsService;
    }

    @PostMapping("/actors")
    public ResponseEntity<EvalActorsResponse> createActors(
            @Valid @RequestBody EvalActorsRequest request) {

        if (!evalEnabled) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Evaluation API is disabled"
            );
        }

        EvalActorsResponse response =
                evalActorsService.createActors(request);

        return ResponseEntity.ok(response);
    }
}