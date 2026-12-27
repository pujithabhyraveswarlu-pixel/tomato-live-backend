package com.pujitha.tomato.service;

import com.pujitha.tomato.entity.*;
import com.pujitha.tomato.repository.*;
import com.pujitha.tomato.exception.OfferExpiredException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RiderOfferService {

    private final OrderRepository orderRepository;
    private final RiderOfferRepository offerRepository;
    private final RiderService riderService;
    private final RiderLocationService riderLocationService;
    private final OrderAssignmentRepository assignmentRepository;

    public RiderOfferService(
            OrderRepository orderRepository,
            RiderOfferRepository offerRepository,
            RiderService riderService,
            RiderLocationService riderLocationService,
            OrderAssignmentRepository assignmentRepository) {

        this.orderRepository = orderRepository;
        this.offerRepository = offerRepository;
        this.riderService = riderService;
        this.riderLocationService = riderLocationService;
        this.assignmentRepository = assignmentRepository;
    }

    // Create First Rider Offer
    @Transactional
    public RiderOffer createOffer(
            Long orderId,
            double restaurantLat,
            double restaurantLon) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId));

        if (order.getStatus() != OrderStatus.ACCEPTED) {
            throw new IllegalStateException(
                    "Only paid orders can receive rider offers");
        }

        if (assignmentRepository.findByOrderId(orderId).isPresent()) {
            throw new IllegalStateException(
                    "Order is already assigned");
        }

        List<RiderOffer> existingOffers =
                offerRepository.findByOrderId(orderId);

        boolean pendingOffer = existingOffers.stream()
                .anyMatch(offer ->
                        offer.getStatus() == OfferStatus.PENDING);

        if (pendingOffer) {
            throw new IllegalStateException(
                    "Order already has a pending offer");
        }

        order.setRestaurantLatitude(restaurantLat);
        order.setRestaurantLongitude(restaurantLon);

        orderRepository.save(order);

        RiderLocation location =
                riderLocationService.findNearestRider(
                        restaurantLat,
                        restaurantLon);

        Rider rider = riderService.getRider(
                location.getRiderId());

        return saveNewOffer(order, rider);
    }

    // Save New Offer - 5 Minutes Expiry
    private RiderOffer saveNewOffer(Order order, Rider rider) {

        LocalDateTime now = LocalDateTime.now();

        RiderOffer offer = new RiderOffer();

        offer.setOrder(order);
        offer.setRider(rider);
        offer.setOfferedAt(now);

        // Offer expires after 5 minutes
        offer.setExpiresAt(now.plusMinutes(5));

        offer.setStatus(OfferStatus.PENDING);

        return offerRepository.save(offer);
    }

    // Accept Rider Offer
    @Transactional(noRollbackFor = OfferExpiredException.class)
    public OrderAssignment acceptOffer(
            Long riderId,
            Long offerId) {

        RiderOffer offer = offerRepository.findById(offerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Offer not found: " + offerId));

        if (!offer.getRider().getId().equals(riderId)) {
            throw new IllegalArgumentException(
                    "This offer does not belong to this rider");
        }

        if (offer.getStatus() != OfferStatus.PENDING) {
            throw new IllegalStateException(
                    "Offer is not pending");
        }

        if (!LocalDateTime.now().isBefore(offer.getExpiresAt())) {

            offer.setStatus(OfferStatus.EXPIRED);
            offerRepository.save(offer);

            throw new OfferExpiredException(
                    "Offer has expired");
        }

        Order order = offer.getOrder();

        if (order.getStatus() != OrderStatus.ACCEPTED) {
            throw new IllegalStateException(
                    "Order payment is not completed");
        }

        if (assignmentRepository.findByOrderId(order.getId()).isPresent()) {
            throw new IllegalStateException(
                    "Order is already assigned");
        }

        if (!riderService.canAcceptOrder(riderId)) {
            throw new IllegalStateException(
                    "Rider capacity is full");
        }

        riderService.assignOrder(riderId);

        OrderAssignment assignment = new OrderAssignment();

        assignment.setOrder(order);
        assignment.setRider(offer.getRider());
        assignment.setAssignedAt(LocalDateTime.now());

        OrderAssignment savedAssignment =
                assignmentRepository.save(assignment);

        offer.setStatus(OfferStatus.ACCEPTED);
        offerRepository.save(offer);

        return savedAssignment;
    }

    // Automatically Process Expired Offers
    @Transactional
    public void processExpiredOffers() {

        LocalDateTime now = LocalDateTime.now();

        List<RiderOffer> expiredPendingOffers =
                offerRepository.findByStatusAndExpiresAtBefore(
                        OfferStatus.PENDING,
                        now
                );

        for (RiderOffer offer : expiredPendingOffers) {
            offer.setStatus(OfferStatus.EXPIRED);
        }

        offerRepository.saveAll(expiredPendingOffers);

        List<RiderOffer> allExpiredOffers =
                offerRepository.findByStatus(OfferStatus.EXPIRED);

        for (RiderOffer oldOffer : allExpiredOffers) {

            Order order = oldOffer.getOrder();

            if (order.getStatus() != OrderStatus.ACCEPTED) {
                continue;
            }

            if (assignmentRepository.findByOrderId(
                    order.getId()).isPresent()) {
                continue;
            }

            boolean anotherPendingOffer =
                    offerRepository.findByOrderId(order.getId())
                            .stream()
                            .anyMatch(offer ->
                                    offer.getStatus() == OfferStatus.PENDING);

            if (anotherPendingOffer) {
                continue;
            }

            Double restaurantLat = order.getRestaurantLatitude();
            Double restaurantLon = order.getRestaurantLongitude();

            if (restaurantLat == null || restaurantLon == null) {

                System.out.println(
                        "Skipping order " + order.getId()
                                + " because restaurant coordinates are missing."
                );

                continue;
            }

            Set<Long> excludedRiderIds =
                    offerRepository.findByOrderId(order.getId())
                            .stream()
                            .map(offer -> offer.getRider().getId())
                            .collect(Collectors.toSet());

            try {

                RiderLocation nextLocation =
                        riderLocationService.findNearestRider(
                                restaurantLat,
                                restaurantLon,
                                excludedRiderIds
                        );

                Rider nextRider =
                        riderService.getRider(
                                nextLocation.getRiderId());

                RiderOffer newOffer =
                        saveNewOffer(order, nextRider);

                System.out.println(
                        "New offer created. Order ID: "
                                + order.getId()
                                + ", Rider ID: "
                                + nextRider.getId()
                                + ", Offer ID: "
                                + newOffer.getId()
                );

            } catch (IllegalArgumentException exception) {

                System.out.println(
                        "No next rider available for order: "
                                + order.getId()
                );
            }
        }
    }
    // Get Pending Offers for Rider
    public List<RiderOffer> getPendingOffersForRider(Long riderId) {
        return offerRepository.findByRiderId(riderId)
                .stream()
                .filter(offer -> offer.getStatus() == OfferStatus.PENDING)
                .toList();
    }
}
