package com.pujitha.tomato.service;

import com.pujitha.tomato.entity.Order;
import com.pujitha.tomato.entity.RiderLocation;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class OrderTrackingService {

    private final ConcurrentHashMap<Long, CopyOnWriteArrayList<SseEmitter>>
            emitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long orderId, Order order) {

        SseEmitter emitter = new SseEmitter(0L);

        emitters.computeIfAbsent(
                orderId,
                key -> new CopyOnWriteArrayList<>()
        ).add(emitter);

        emitter.onCompletion(() -> removeEmitter(orderId, emitter));
        emitter.onTimeout(() -> removeEmitter(orderId, emitter));
        emitter.onError(error -> removeEmitter(orderId, emitter));

        try {
            emitter.send(
                    SseEmitter.event()
                            .name("order-update")
                            .data(order)
            );
        } catch (IOException exception) {
            removeEmitter(orderId, emitter);
        }

        return emitter;
    }

    public void publishUpdate(Order order) {

        Long orderId = order.getId();

        List<SseEmitter> orderEmitters = emitters.get(orderId);

        if (orderEmitters == null) {
            return;
        }

        for (SseEmitter emitter : orderEmitters) {

            try {
                emitter.send(
                        SseEmitter.event()
                                .name("order-update")
                                .data(order)
                );
            } catch (IOException exception) {
                removeEmitter(orderId, emitter);
            }
        }
    }

    // Publish Rider Live Location
    public void publishRiderLocation(
            Long orderId,
            RiderLocation location) {

        List<SseEmitter> orderEmitters = emitters.get(orderId);

        if (orderEmitters == null) {
            return;
        }

        Map<String, Object> locationData = Map.of(
                "orderId", orderId,
                "riderId", location.getRiderId(),
                "latitude", location.getLatitude(),
                "longitude", location.getLongitude(),
                "updatedAt", location.getUpdatedAt()
        );

        for (SseEmitter emitter : orderEmitters) {

            try {
                emitter.send(
                        SseEmitter.event()
                                .name("rider-location")
                                .data(locationData)
                );
            } catch (IOException exception) {
                removeEmitter(orderId, emitter);
            }
        }
    }

    private void removeEmitter(
            Long orderId,
            SseEmitter emitter) {

        List<SseEmitter> orderEmitters = emitters.get(orderId);

        if (orderEmitters != null) {

            orderEmitters.remove(emitter);

            if (orderEmitters.isEmpty()) {
                emitters.remove(orderId, orderEmitters);
            }
        }
    }
}