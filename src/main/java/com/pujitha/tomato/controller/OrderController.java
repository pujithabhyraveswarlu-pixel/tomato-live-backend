package com.pujitha.tomato.controller;

import com.pujitha.tomato.dto.OrderRequest;
import com.pujitha.tomato.entity.Order;
import com.pujitha.tomato.entity.OrderStatus;
import com.pujitha.tomato.service.OrderService;
import com.pujitha.tomato.service.OrderTrackingService;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderTrackingService orderTrackingService;

    public OrderController(
            OrderService orderService,
            OrderTrackingService orderTrackingService) {

        this.orderService = orderService;
        this.orderTrackingService = orderTrackingService;
    }

    // Create Order
    @PostMapping
    public Order createOrder(
            @Valid @RequestBody OrderRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false)
            String idempotencyKey) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency-Key header is required"
            );
        }

        return orderService.createOrder(
                request.getCustomerName(),
                request.getRestaurantName(),
                request.getTotal(),
                idempotencyKey,
                request.getRestaurantLatitude(),
                request.getRestaurantLongitude()
        );
    }

    // Get Order By ID
    @GetMapping("/{id}")
    public Order getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id);
    }

    // Update Order Status
    @PostMapping("/{id}/status")
    public Order updateOrderStatus(
            @PathVariable Long id,
            @RequestBody OrderStatus status) {

        return orderService.updateOrderStatus(id, status);
    }

    // Live Order Tracking using SSE
    @GetMapping(
            value = "/{id}/track",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter trackOrder(@PathVariable Long id) {

        Order order = orderService.getOrderById(id);

        return orderTrackingService.subscribe(id, order);
    }
}