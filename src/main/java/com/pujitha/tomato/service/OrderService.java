package com.pujitha.tomato.service;

import com.pujitha.tomato.entity.Order;
import com.pujitha.tomato.entity.OrderStatus;
import com.pujitha.tomato.exception.OrderNotFoundException;
import com.pujitha.tomato.repository.OrderRepository;
import com.pujitha.tomato.repository.OrderAssignmentRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderAssignmentRepository orderAssignmentRepository;
    private final RiderService riderService;
    private final OrderTrackingService orderTrackingService;

    public OrderService(
            OrderRepository orderRepository,
            OrderAssignmentRepository orderAssignmentRepository,
            RiderService riderService,
            OrderTrackingService orderTrackingService) {

        this.orderRepository = orderRepository;
        this.orderAssignmentRepository = orderAssignmentRepository;
        this.riderService = riderService;
        this.orderTrackingService = orderTrackingService;
    }

    // Create Order with Idempotency
    public Order createOrder(
            String customerName,
            String restaurantName,
            BigDecimal total,
            String idempotencyKey,
            Double restaurantLatitude,
            Double restaurantLongitude) {

        var existingOrder =
                orderRepository.findByIdempotencyKey(idempotencyKey);

        if (existingOrder.isPresent()) {
            return existingOrder.get();
        }

        Order order = new Order();

        order.setCustomerName(customerName);
        order.setRestaurantName(restaurantName);
        order.setTotal(total);
        order.setRestaurantLatitude(restaurantLatitude);
        order.setRestaurantLongitude(restaurantLongitude);
        order.setStatus(OrderStatus.PLACED);
        order.setCreatedAt(LocalDateTime.now());
        order.setIdempotencyKey(idempotencyKey);

        try {
            return orderRepository.saveAndFlush(order);
        } catch (DataIntegrityViolationException exception) {
            return orderRepository.findByIdempotencyKey(idempotencyKey)
                    .orElseThrow(() -> exception);
        }
    }

    // Get Order By ID
    public Order getOrderById(Long id) {

        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new OrderNotFoundException(
                                "Order not found with ID: " + id
                        ));
    }

    // Update Order Status
    @Transactional
    public Order updateOrderStatus(Long id, OrderStatus newStatus) {

        Order order = getOrderById(id);

        OrderStatus currentStatus = order.getStatus();

        boolean validTransition = false;

        if (currentStatus == OrderStatus.PLACED &&
                (newStatus == OrderStatus.ACCEPTED ||
                        newStatus == OrderStatus.CANCELLED)) {

            validTransition = true;
        }
        else if (currentStatus == OrderStatus.ACCEPTED &&
                (newStatus == OrderStatus.READY ||
                        newStatus == OrderStatus.CANCELLED)) {

            validTransition = true;
        }
        else if (currentStatus == OrderStatus.READY &&
                newStatus == OrderStatus.PICKED_UP) {

            validTransition = true;
        }
        else if (currentStatus == OrderStatus.PICKED_UP &&
                newStatus == OrderStatus.DELIVERED) {

            validTransition = true;
        }

        if (!validTransition) {
            throw new IllegalStateException(
                    "Invalid order status transition: "
                            + currentStatus + " to " + newStatus
            );
        }

        // Release rider capacity after delivery or cancellation
        if (newStatus == OrderStatus.DELIVERED ||
                newStatus == OrderStatus.CANCELLED) {

            var assignment = orderAssignmentRepository.findByOrderId(id);

            if (newStatus == OrderStatus.DELIVERED &&
                    assignment.isEmpty()) {

                throw new IllegalStateException(
                        "Order assignment not found"
                );
            }

            assignment.ifPresent(existingAssignment -> {

                Long riderId = existingAssignment.getRider().getId();

                riderService.completeOrder(riderId);
            });
        }

        order.setStatus(newStatus);

        Order updatedOrder = orderRepository.save(order);

        // Publish live order status update
        orderTrackingService.publishUpdate(updatedOrder);

        return updatedOrder;
    }
}
