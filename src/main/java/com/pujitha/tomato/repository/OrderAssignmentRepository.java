package com.pujitha.tomato.repository;

import com.pujitha.tomato.entity.OrderAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderAssignmentRepository
        extends JpaRepository<OrderAssignment, Long> {

    Optional<OrderAssignment> findByOrderId(Long orderId);

    List<OrderAssignment> findByRiderId(Long riderId);
}