package com.pujitha.tomato.controller;

import com.pujitha.tomato.dto.RiderLocationRequest;
import com.pujitha.tomato.entity.RiderLocation;
import com.pujitha.tomato.service.RiderLocationService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/riders")
public class RiderLocationController {

    private final RiderLocationService riderLocationService;

    public RiderLocationController(
            RiderLocationService riderLocationService) {
        this.riderLocationService = riderLocationService;
    }

    // Update Rider Location
    @PostMapping("/{id}/location")
    public RiderLocation updateLocation(
            @PathVariable Long id,
            @Valid @RequestBody RiderLocationRequest request) {

        return riderLocationService.updateLocation(id, request);
    }

    // Get Rider Location
    @GetMapping("/{id}/location")
    public RiderLocation getLocation(@PathVariable Long id) {

        return riderLocationService.getLocation(id);
    }

    // Calculate distance between two locations
    @GetMapping("/distance")
    public Map<String, Object> calculateDistance(
            @RequestParam double lat1,
            @RequestParam double lon1,
            @RequestParam double lat2,
            @RequestParam double lon2) {

        double distance = riderLocationService.calculateDistance(
                lat1, lon1, lat2, lon2
        );

        return Map.of(
                "distanceInKm", Math.round(distance * 100.0) / 100.0
        );
    }

    // Check Rider Online or Offline
    @GetMapping("/{id}/status")
    public Map<String, Object> getRiderStatus(
            @PathVariable Long id) {

        boolean online = riderLocationService.isRiderOnline(id);

        return Map.of(
                "riderId", id,
                "status", online ? "ONLINE" : "OFFLINE"
        );
    }
    // Find nearest online rider
    @GetMapping("/nearest")
    public RiderLocation findNearestRider(
            @RequestParam double restaurantLat,
            @RequestParam double restaurantLon) {

        return riderLocationService.findNearestRider(
                restaurantLat,
                restaurantLon
        );
    }
}