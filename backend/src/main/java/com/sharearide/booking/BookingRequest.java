package com.sharearide.booking;

import com.sharearide.common.BaseEntity;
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
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "booking_requests")
@Getter
@Setter
@NoArgsConstructor
public class BookingRequest extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ride_offer_id", nullable = false)
    private RideOffer rideOffer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_user_id", nullable = false)
    private User requester;

    @Column(name = "seats_requested", nullable = false)
    private short seatsRequested = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private BookingRequestStatus status = BookingRequestStatus.PENDING;

    @Column(name = "responded_at")
    private Instant respondedAt;
}
