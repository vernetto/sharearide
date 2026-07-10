package com.sharearide.messaging;

import com.sharearide.common.CreatedAtEntity;
import com.sharearide.ride.RideOffer;
import com.sharearide.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "message_threads",
        uniqueConstraints = @UniqueConstraint(columnNames = {"ride_offer_id", "initiator_user_id"}))
@Getter
@Setter
@NoArgsConstructor
public class MessageThread extends CreatedAtEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ride_offer_id", nullable = false)
    private RideOffer rideOffer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "initiator_user_id", nullable = false)
    private User initiator;

    /** Denormalized from {@code rideOffer.driver} at creation time so a later ride-offer edit
     * (e.g. a different driver taking over) can't retroactively change thread ownership. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_user_id", nullable = false)
    private User driver;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ThreadStatus status = ThreadStatus.OPEN;

    @Column(name = "last_message_at")
    private Instant lastMessageAt;
}
