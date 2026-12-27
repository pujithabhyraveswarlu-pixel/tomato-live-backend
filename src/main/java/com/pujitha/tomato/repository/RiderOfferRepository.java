package com.pujitha.tomato.repository;

import com.pujitha.tomato.entity.RiderOffer;
import com.pujitha.tomato.entity.OfferStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RiderOfferRepository
        extends JpaRepository<RiderOffer, Long> {

    List<RiderOffer> findByRiderId(Long riderId);

    Optional<RiderOffer> findByIdAndStatus(
            Long id,
            OfferStatus status
    );

    List<RiderOffer> findByRiderIdAndStatus(
            Long riderId,
            OfferStatus status
    );

    List<RiderOffer> findByOrderId(Long orderId);

    List<RiderOffer> findByStatusAndExpiresAtBefore(
            OfferStatus status,
            LocalDateTime time
    );

    // Get all expired offers for retry
    List<RiderOffer> findByStatus(OfferStatus status);
}