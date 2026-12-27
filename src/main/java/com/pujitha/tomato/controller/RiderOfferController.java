package com.pujitha.tomato.controller;

import com.pujitha.tomato.entity.RiderOffer;
import com.pujitha.tomato.entity.OfferStatus;
import com.pujitha.tomato.repository.RiderOfferRepository;
import com.pujitha.tomato.service.RiderOfferService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class RiderOfferController {

    private final RiderOfferService riderOfferService;
    private final RiderOfferRepository offerRepository;

    public RiderOfferController(
            RiderOfferService riderOfferService,
            RiderOfferRepository offerRepository) {

        this.riderOfferService = riderOfferService;
        this.offerRepository = offerRepository;
    }

    // Create Offer
    @PostMapping("/dispatch/{orderId}/offer")
    public RiderOffer createOffer(
            @PathVariable Long orderId,
            @RequestParam double restaurantLat,
            @RequestParam double restaurantLon) {

        return riderOfferService.createOffer(
                orderId,
                restaurantLat,
                restaurantLon
        );
    }

    // Get Rider Offers

    // Accept Offer
    @PostMapping("/riders/{id}/offers/{offerId}/accept")
    public Object acceptOffer(
            @PathVariable Long id,
            @PathVariable Long offerId) {

        return riderOfferService.acceptOffer(id, offerId);
    }
}