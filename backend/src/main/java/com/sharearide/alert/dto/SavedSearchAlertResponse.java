package com.sharearide.alert.dto;

import com.sharearide.alert.SavedSearchAlert;
import com.sharearide.city.dto.CityResponse;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record SavedSearchAlertResponse(
        UUID id,
        UUID communityId,
        CityResponse originCity,
        CityResponse destinationCity,
        LocalDate rideDate,
        boolean active,
        Instant createdAt) {

    public static SavedSearchAlertResponse from(SavedSearchAlert alert) {
        return new SavedSearchAlertResponse(
                alert.getId(),
                alert.getCommunity().getId(),
                alert.getOriginCity() != null ? CityResponse.from(alert.getOriginCity()) : null,
                alert.getDestinationCity() != null ? CityResponse.from(alert.getDestinationCity()) : null,
                alert.getRideDate(),
                alert.isActive(),
                alert.getCreatedAt());
    }
}
