package com.pujitha.tomato.controller;

import com.pujitha.tomato.entity.Rider;
import com.pujitha.tomato.entity.RiderOffer;
import com.pujitha.tomato.service.RiderService;
import com.pujitha.tomato.service.RiderOfferService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/riders")
public class RiderController {

    private final RiderService riderService;
    private final RiderOfferService riderOfferService;

    public RiderController(
            RiderService riderService,
            RiderOfferService riderOfferService) {

        this.riderService = riderService;
        this.riderOfferService = riderOfferService;
    }

    @PostMapping
    public Rider createRider(
            @RequestParam String name,
            @RequestParam(defaultValue = "2") int capacity) {

        return riderService.createRider(name, capacity);
    }

    @GetMapping("/{id}")
    public Rider getRider(@PathVariable Long id) {
        return riderService.getRider(id);
    }

    @GetMapping("/{id}/availability")
    public boolean checkAvailability(@PathVariable Long id) {
        return riderService.canAcceptOrder(id);
    }

    @PostMapping("/{id}/assign")
    public Rider assignOrder(@PathVariable Long id) {
        return riderService.assignOrder(id);
    }

    @PostMapping("/{id}/complete")
    public Rider completeOrder(@PathVariable Long id) {
        return riderService.completeOrder(id);
    }

    // Get Rider Pending Offers
    @GetMapping("/{id}/offers")
    public Map<String, Object> getRiderOffers(@PathVariable Long id) {

        List<Map<String, Object>> offers =
                riderOfferService.getPendingOffersForRider(id)
                        .stream()
                        .map(offer -> Map.<String, Object>of(
                                "offer_id", offer.getId(),
                                "order_id", offer.getOrder().getId()
                        ))
                        .toList();

        return Map.of("offers", offers);
    }
}