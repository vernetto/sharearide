package com.sharearide.ride.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record CreateRideOfferRequest(
        @NotNull(message = "{validation.required}") UUID originCityId,
        @NotNull(message = "{validation.required}") UUID destinationCityId,
        @NotNull(message = "{validation.required}") @FutureOrPresent LocalDate departureDate,
        @NotNull(message = "{validation.required}") LocalTime departureTime,
        @Min(1) @Max(8) short seatsTotal,
        @Size(max = 2000) String notes) {}
