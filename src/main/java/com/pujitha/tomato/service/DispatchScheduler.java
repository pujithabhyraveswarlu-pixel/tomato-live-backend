package com.pujitha.tomato.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DispatchScheduler {

    private final RiderOfferService riderOfferService;

    public DispatchScheduler(RiderOfferService riderOfferService) {
        this.riderOfferService = riderOfferService;
    }

    // Check expired offers every 5 seconds
    @Scheduled(fixedDelay = 5000)
    public void processExpiredOffers() {

        System.out.println("Checking expired rider offers...");

        riderOfferService.processExpiredOffers();
    }
}