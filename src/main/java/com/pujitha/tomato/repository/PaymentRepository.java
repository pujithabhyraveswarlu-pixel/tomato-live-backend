package com.pujitha.tomato.repository;

import com.pujitha.tomato.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Find payment using webhook event ID
    Optional<Payment> findByEventId(String eventId);

    // Find payment using order ID
    Optional<Payment> findByOrderId(Long orderId);
}