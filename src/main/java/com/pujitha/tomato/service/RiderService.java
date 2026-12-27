package com.pujitha.tomato.service;

import com.pujitha.tomato.entity.Rider;
import com.pujitha.tomato.repository.RiderRepository;

import org.springframework.stereotype.Service;

@Service
public class RiderService {

    private final RiderRepository riderRepository;

    public RiderService(RiderRepository riderRepository) {
        this.riderRepository = riderRepository;
    }

    // Create Rider
    public Rider createRider(String name, int capacity) {

        Rider rider = new Rider();

        rider.setName(name);
        rider.setAvailable(true);
        rider.setCapacity(capacity);
        rider.setActiveOrders(0);

        return riderRepository.save(rider);
    }

    // Get Rider By ID
    public Rider getRider(Long id) {

        return riderRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Rider not found: " + id
                        ));
    }

    // Check Rider Availability
    public boolean canAcceptOrder(Long riderId) {

        Rider rider = getRider(riderId);

        return rider.isAvailable()
                && rider.getActiveOrders() < rider.getCapacity();
    }

    // Assign Order to Rider
    public Rider assignOrder(Long riderId) {

        Rider rider = getRider(riderId);

        if (!canAcceptOrder(riderId)) {
            throw new IllegalStateException(
                    "Rider is not available or capacity is full"
            );
        }

        rider.setActiveOrders(rider.getActiveOrders() + 1);

        return riderRepository.save(rider);
    }

    // Complete Rider Order
    public Rider completeOrder(Long riderId) {

        Rider rider = getRider(riderId);

        if (rider.getActiveOrders() <= 0) {
            throw new IllegalStateException(
                    "Rider has no active orders"
            );
        }

        rider.setActiveOrders(rider.getActiveOrders() - 1);

        return riderRepository.save(rider);
    }
}