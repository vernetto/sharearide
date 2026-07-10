package com.sharearide.booking;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRequestRepository extends JpaRepository<BookingRequest, UUID> {

    List<BookingRequest> findByRideOfferId(UUID rideOfferId);

    Page<BookingRequest> findByRequesterId(UUID requesterId, Pageable pageable);

    Optional<BookingRequest> findByRideOfferIdAndRequesterIdAndStatus(
            UUID rideOfferId, UUID requesterId, BookingRequestStatus status);
}
