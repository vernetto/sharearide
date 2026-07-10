package com.sharearide.booking.dto;

import com.sharearide.booking.BookingRequest;
import com.sharearide.booking.BookingRequestStatus;
import java.time.Instant;
import java.util.UUID;

public record BookingRequestResponse(
        UUID id,
        UUID rideOfferId,
        UUID threadId,
        UUID requesterId,
        String requesterName,
        String requesterAvatarUrl,
        int seatsRequested,
        BookingRequestStatus status,
        Instant respondedAt,
        Instant createdAt) {

    public static BookingRequestResponse of(BookingRequest booking, UUID threadId) {
        return new BookingRequestResponse(
                booking.getId(),
                booking.getRideOffer().getId(),
                threadId,
                booking.getRequester().getId(),
                booking.getRequester().getDisplayName(),
                booking.getRequester().getAvatarUrl(),
                booking.getSeatsRequested(),
                booking.getStatus(),
                booking.getRespondedAt(),
                booking.getCreatedAt());
    }
}
