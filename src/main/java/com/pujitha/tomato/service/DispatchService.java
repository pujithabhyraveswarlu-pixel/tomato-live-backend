package com.pujitha.tomato.service;

import com.pujitha.tomato.entity.Order;
import com.pujitha.tomato.entity.OrderAssignment;
import com.pujitha.tomato.entity.OrderStatus;
import com.pujitha.tomato.entity.Rider;
import com.pujitha.tomato.entity.RiderLocation;
import com.pujitha.tomato.repository.OrderAssignmentRepository;
import com.pujitha.tomato.repository.OrderRepository;
import com.pujitha.tomato.repository.RiderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DispatchService {

    private final OrderRepository orderRepository;
    private final RiderRepository riderRepository;
    private final OrderAssignmentRepository assignmentRepository;
    private final RiderLocationService riderLocationService;
    private final RiderService riderService;

    public DispatchService(
            OrderRepository orderRepository,
            RiderRepository riderRepository,
            OrderAssignmentRepository assignmentRepository,
            RiderLocationService riderLocationService,
            RiderService riderService) {

        this.orderRepository = orderRepository;
        this.riderRepository = riderRepository;
        this.assignmentRepository = assignmentRepository;
        this.riderLocationService = riderLocationService;
        this.riderService = riderService;
    }

    // Assign nearest available rider to an accepted order
    @Transactional
    public OrderAssignment dispatchOrder(
            Long orderId,
            double restaurantLat,
            double restaurantLon) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId
                        ));

        if (order.getStatus() != OrderStatus.ACCEPTED) {
            throw new IllegalStateException(
                    "Only ACCEPTED orders can be dispatched"
            );
        }

        if (assignmentRepository.findByOrderId(orderId).isPresent()) {
            throw new IllegalStateException(
                    "Order is already assigned"
            );
        }

        RiderLocation nearestLocation =
                riderLocationService.findNearestRider(
                        restaurantLat,
                        restaurantLon
                );

        Rider rider = riderService.getRider(
                nearestLocation.getRiderId()
        );

        riderService.assignOrder(rider.getId());

        OrderAssignment assignment = new OrderAssignment();
        assignment.setOrder(order);
        assignment.setRider(rider);
        assignment.setAssignedAt(LocalDateTime.now());

        return assignmentRepository.save(assignment);
    }
}
