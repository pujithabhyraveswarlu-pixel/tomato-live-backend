package com.pujitha.tomato.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class PaymentSignatureService {

    @Value("${payment.webhook.secret}")
    private String webhookSecret;

    public boolean verifySignature(String rawBody, String signatureHeader) {

        try {
            if (signatureHeader == null || signatureHeader.isBlank()) {
                return false;
            }

            String timestamp = null;
            String receivedSignature = null;

            String[] parts = signatureHeader.split(",");

            for (String part : parts) {

                String[] keyValue = part.split("=", 2);

                if (keyValue.length != 2) {
                    return false;
                }

                if (keyValue[0].trim().equals("t")) {
                    timestamp = keyValue[1].trim();
                }

                if (keyValue[0].trim().equals("v1")) {
                    receivedSignature = keyValue[1].trim();
                }
            }

            if (timestamp == null || receivedSignature == null) {
                return false;
            }

            // Timestamp validation
            long webhookTimestamp = Long.parseLong(timestamp);

            long currentTimestamp = System.currentTimeMillis() / 1000;

            if (Math.abs(currentTimestamp - webhookTimestamp) > 300) {
                return false;
            }

            // Create signed payload
            String signedPayload = timestamp + "." + rawBody;

            // HMAC SHA256
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(secretKey);

            byte[] hash = mac.doFinal(
                    signedPayload.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder expectedSignature = new StringBuilder();

            for (byte b : hash) {
                expectedSignature.append(String.format("%02x", b));
            }

            return MessageDigest.isEqual(
                    expectedSignature.toString().getBytes(StandardCharsets.UTF_8),
                    receivedSignature.getBytes(StandardCharsets.UTF_8)
            );

        } catch (Exception exception) {
            return false;
        }
    }
}