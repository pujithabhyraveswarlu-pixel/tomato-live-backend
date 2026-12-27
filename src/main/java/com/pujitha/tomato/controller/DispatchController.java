package com.pujitha.tomato.controller;

import com.pujitha.tomato.entity.OrderAssignment;
import com.pujitha.tomato.service.DispatchService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dispatch")
public class DispatchController {

    private final DispatchService dispatchService;

    public DispatchController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    // Dispatch order to nearest available rider
    @PostMapping("/{orderId}")
    public OrderAssignment dispatchOrder(
            @PathVariable Long orderId,
            @RequestParam double restaurantLat,
            @RequestParam double restaurantLon) {

        return dispatchService.dispatchOrder(
                orderId,
                restaurantLat,
                restaurantLon
        );
    }
}