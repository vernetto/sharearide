package com.sharearide.messaging;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageThreadRepository extends JpaRepository<MessageThread, UUID> {

    Optional<MessageThread> findByRideOfferIdAndInitiatorId(UUID rideOfferId, UUID initiatorId);

    Page<MessageThread> findByInitiatorIdOrDriverIdOrderByLastMessageAtDesc(
            UUID initiatorId, UUID driverId, Pageable pageable);
}
