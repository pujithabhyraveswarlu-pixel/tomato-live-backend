package com.pujitha.tomato.controller;

import com.pujitha.tomato.dto.PaymentWebhookRequest;
import com.pujitha.tomato.entity.Payment;
import com.pujitha.tomato.service.PaymentWebhookService;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentWebhookController {

    private final PaymentWebhookService paymentWebhookService;
    private final ObjectMapper objectMapper;

    public PaymentWebhookController(
            PaymentWebhookService paymentWebhookService,
            ObjectMapper objectMapper) {

        this.paymentWebhookService = paymentWebhookService;
        this.objectMapper = objectMapper;
    }

    // Payment Webhook API
    @PostMapping("/webhook")
    public Payment receiveWebhook(
            @RequestBody String rawBody,
            @RequestHeader("X-Signature") String signatureHeader) {

        try {

            PaymentWebhookRequest request =
                    objectMapper.readValue(
                            rawBody,
                            PaymentWebhookRequest.class
                    );

            return paymentWebhookService.processWebhook(
                    rawBody,
                    signatureHeader,
                    request
            );

        } catch (JacksonException exception) {

            throw new IllegalArgumentException(
                    "Invalid payment webhook JSON"
            );
        }
    }
}