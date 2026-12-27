package com.pujitha.tomato.service;

import com.pujitha.tomato.dto.SupportAskRequest;
import com.pujitha.tomato.dto.SupportAskResponse;
import com.pujitha.tomato.entity.Order;
import com.pujitha.tomato.entity.OrderAssignment;
import com.pujitha.tomato.entity.RiderLocation;
import com.pujitha.tomato.repository.OrderRepository;
import com.pujitha.tomato.repository.OrderAssignmentRepository;
import com.pujitha.tomato.repository.RiderLocationRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class SupportService {

    private final OrderRepository orderRepository;
    private final OrderAssignmentRepository orderAssignmentRepository;
    private final RiderLocationRepository riderLocationRepository;

    public SupportService(
            OrderRepository orderRepository,
            OrderAssignmentRepository orderAssignmentRepository,
            RiderLocationRepository riderLocationRepository) {

        this.orderRepository = orderRepository;
        this.orderAssignmentRepository = orderAssignmentRepository;
        this.riderLocationRepository = riderLocationRepository;
    }

    public SupportAskResponse answerQuestion(SupportAskRequest request) {

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));

        String status = order.getStatus().name();
        String question = request.getQuestion().toLowerCase();

        String answer;
        String delayReason = null;

        Double latitude = null;
        Double longitude = null;

        Optional<OrderAssignment> assignment =
                orderAssignmentRepository.findByOrderId(order.getId());

        if (assignment.isPresent()) {

            Long riderId = assignment.get().getRider().getId();

            Optional<RiderLocation> location =
                    riderLocationRepository.findByRiderId(riderId);

            if (location.isPresent()) {

                RiderLocation riderLocation = location.get();

                latitude = riderLocation.getLatitude();
                longitude = riderLocation.getLongitude();

                LocalDateTime lastUpdated =
                        riderLocation.getUpdatedAt();

                if (lastUpdated == null ||
                        lastUpdated.isBefore(LocalDateTime.now().minusSeconds(60))) {

                    delayReason = "Rider location is not updated recently";
                }
            }
        }

        if (status.equals("DELIVERED")) {

            answer = "Your order has been delivered successfully.";

        } else if (status.equals("CANCELLED")) {

            answer = "Your order has been cancelled.";

        } else if (status.equals("PLACED")) {

            answer = "Your order is placed and waiting for payment confirmation.";
            delayReason = "Payment confirmation pending";

        } else if (status.equals("ACCEPTED")) {

            answer = "Your order has been accepted by the restaurant and is being prepared.";
            if (delayReason == null) {
                delayReason = "Restaurant preparation in progress";
            }

        } else if (status.equals("READY")) {

            answer = "Your order is ready and waiting for rider pickup.";
            if (delayReason == null) {
                delayReason = "Waiting for rider pickup";
            }

        } else if (status.equals("PICKED_UP")) {

            answer = "Your order has been picked up and is on the way.";

        } else {

            answer = "Your order status is " + status;
        }

        if (question.contains("where") && latitude != null) {
            answer += " Rider's latest location is available.";
        }

        if (question.contains("delay") && delayReason != null) {
            answer += " Delay reason: " + delayReason;
        }

        return new SupportAskResponse(
                order.getId(),
                status,
                answer,
                delayReason,
                latitude,
                longitude
        );
    }
}