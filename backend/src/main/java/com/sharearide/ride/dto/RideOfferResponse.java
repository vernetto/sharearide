package com.sharearide.ride.dto;

import com.sharearide.city.dto.CityResponse;
import com.sharearide.ride.RideOffer;
import com.sharearide.ride.RideOfferStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record RideOfferResponse(
        UUID id,
        UUID communityId,
        DriverSummary driver,
        CityResponse originCity,
        CityResponse destinationCity,
        LocalDate departureDate,
        LocalTime departureTime,
        int seatsTotal,
        int seatsAvailable,
        String notes,
        RideOfferStatus status,
        boolean past,
        Instant createdAt) {

    public record DriverSummary(UUID id, String displayName, String avatarUrl) {}

    public static RideOfferResponse from(RideOffer ride) {
        return new RideOfferResponse(
                ride.getId(),
                ride.getCommunity().getId(),
                new DriverSummary(
                        ride.getDriver().getId(), ride.getDriver().getDisplayName(), ride.getDriver().getAvatarUrl()),
                CityResponse.from(ride.getOriginCity()),
                CityResponse.from(ride.getDestinationCity()),
                ride.getDepartureDate(),
                ride.getDepartureTime(),
                ride.getSeatsTotal(),
                ride.getSeatsAvailable(),
                ride.getNotes(),
                ride.getStatus(),
                ride.isPast(),
                ride.getCreatedAt());
    }
}
