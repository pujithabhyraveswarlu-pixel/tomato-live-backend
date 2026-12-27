package com.pujitha.tomato.service;

import com.pujitha.tomato.dto.RiderLocationRequest;
import com.pujitha.tomato.entity.OrderAssignment;
import com.pujitha.tomato.entity.OrderStatus;
import com.pujitha.tomato.entity.RiderLocation;
import com.pujitha.tomato.repository.OrderAssignmentRepository;
import com.pujitha.tomato.repository.RiderLocationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

@Service
public class RiderLocationService {

    private final RiderLocationRepository riderLocationRepository;
    private final RiderService riderService;
    private final OrderAssignmentRepository orderAssignmentRepository;
    private final OrderTrackingService orderTrackingService;

    public RiderLocationService(
            RiderLocationRepository riderLocationRepository,
            RiderService riderService,
            OrderAssignmentRepository orderAssignmentRepository,
            OrderTrackingService orderTrackingService) {

        this.riderLocationRepository = riderLocationRepository;
        this.riderService = riderService;
        this.orderAssignmentRepository = orderAssignmentRepository;
        this.orderTrackingService = orderTrackingService;
    }

    @Transactional
    public RiderLocation updateLocation(
            Long riderId,
            RiderLocationRequest request) {

        RiderLocation location = riderLocationRepository
                .findByRiderId(riderId)
                .orElse(new RiderLocation());

        location.setRiderId(riderId);
        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());
        location.setUpdatedAt(LocalDateTime.now());

        RiderLocation savedLocation =
                riderLocationRepository.save(location);

        // Find orders assigned to this rider
        var assignments =
                orderAssignmentRepository.findByRiderId(riderId);

        System.out.println(
                "Assigned orders for rider " + riderId + ": "
                        + assignments.size()
        );

        for (OrderAssignment assignment : assignments) {

            var order = assignment.getOrder();

            if (order.getStatus() != null
                    && order.getStatus() != OrderStatus.DELIVERED
                    && order.getStatus() != OrderStatus.CANCELLED) {

                System.out.println(
                        "Publishing rider location for order: "
                                + order.getId()
                );

                orderTrackingService.publishRiderLocation(
                        order.getId(),
                        savedLocation
                );
            }
        }

        return savedLocation;
    }

    public RiderLocation getLocation(Long riderId) {

        return riderLocationRepository.findByRiderId(riderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Rider location not found: " + riderId
                        ));
    }

    public boolean isRiderOnline(Long riderId) {

        RiderLocation location = getLocation(riderId);

        LocalDateTime lastUpdated = location.getUpdatedAt();

        return lastUpdated.isAfter(
                LocalDateTime.now().minusSeconds(60)
        );
    }

    public double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {

        final int EARTH_RADIUS = 6371;

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2)
                * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2)
                * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return EARTH_RADIUS * c;
    }

    public RiderLocation findNearestRider(
            double restaurantLat,
            double restaurantLon) {

        return findNearestRider(
                restaurantLat,
                restaurantLon,
                Set.of()
        );
    }

    public RiderLocation findNearestRider(
            double restaurantLat,
            double restaurantLon,
            Set<Long> excludedRiderIds) {

        double maxRadius = 5.0;

        return riderLocationRepository.findAll()
                .stream()
                .filter(rider ->
                        !excludedRiderIds.contains(rider.getRiderId()))
                .filter(rider ->
                        isRiderOnline(rider.getRiderId()))
                .filter(rider ->
                        calculateDistance(
                                restaurantLat,
                                restaurantLon,
                                rider.getLatitude(),
                                rider.getLongitude()
                        ) <= maxRadius)
                .filter(rider ->
                        riderService.canAcceptOrder(rider.getRiderId()))
                .min((rider1, rider2) -> {

                    double distance1 = calculateDistance(
                            restaurantLat,
                            restaurantLon,
                            rider1.getLatitude(),
                            rider1.getLongitude()
                    );

                    double distance2 = calculateDistance(
                            restaurantLat,
                            restaurantLon,
                            rider2.getLatitude(),
                            rider2.getLongitude()
                    );

                    return Double.compare(distance1, distance2);
                })
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No available online riders within 5 KM"
                        ));
    }
}
