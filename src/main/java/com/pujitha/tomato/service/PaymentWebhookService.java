package com.pujitha.tomato.service;

import com.pujitha.tomato.dto.PaymentWebhookRequest;
import com.pujitha.tomato.entity.Order;
import com.pujitha.tomato.entity.Payment;
import com.pujitha.tomato.entity.PaymentStatus;
import com.pujitha.tomato.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PaymentWebhookService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final PaymentSignatureService signatureService;

    public PaymentWebhookService(
            PaymentRepository paymentRepository,
            OrderService orderService,
            PaymentSignatureService signatureService) {

        this.paymentRepository = paymentRepository;
        this.orderService = orderService;
        this.signatureService = signatureService;
    }

    @Transactional
    public Payment processWebhook(
            String rawBody,
            String signatureHeader,
            PaymentWebhookRequest request) {

        // 1. Verify webhook signature
        boolean validSignature =
                signatureService.verifySignature(rawBody, signatureHeader);

        if (!validSignature) {
            throw new IllegalArgumentException(
                    "Invalid payment webhook signature"
            );
        }

        // 2. Validate webhook data
        if (request.getId() == null || request.getId().isBlank()
                || request.getData() == null
                || request.getData().getOrder_id() == null
                || request.getData().getAmount() == null) {

            throw new IllegalArgumentException(
                    "Invalid payment webhook data"
            );
        }

        // 3. Check duplicate webhook event
        var existingPayment =
                paymentRepository.findByEventId(request.getId());

        if (existingPayment.isPresent()) {
            return existingPayment.get();
        }

        // 4. Check event type
        if (!"payment.succeeded".equals(request.getType())) {
            throw new IllegalArgumentException(
                    "Unsupported payment event type"
            );
        }

        // 5. Find order
        Order order = orderService.getOrderById(
                request.getData().getOrder_id()
        );

        // 6. Verify payment amount
        if (order.getTotal().compareTo(
                request.getData().getAmount()) != 0) {

            throw new IllegalArgumentException(
                    "Payment amount does not match order total"
            );
        }

        // 7. Check whether order is already paid
        if (paymentRepository.findByOrderId(order.getId()).isPresent()) {
            throw new IllegalStateException(
                    "Payment already exists for this order"
            );
        }

        // 8. Create payment record
        Payment payment = new Payment();

        payment.setEventId(request.getId());
        payment.setOrder(order);
        payment.setAmount(request.getData().getAmount());
        payment.setStatus(PaymentStatus.SUCCEEDED);
        payment.setProcessedAt(LocalDateTime.now());

        paymentRepository.save(payment);

        // 9. Accept order only after payment success
        orderService.updateOrderStatus(
                order.getId(),
                com.pujitha.tomato.entity.OrderStatus.ACCEPTED
        );

        return payment;
    }
}