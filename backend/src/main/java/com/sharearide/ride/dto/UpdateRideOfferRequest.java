package com.sharearide.ride.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

public record UpdateRideOfferRequest(
        LocalDate departureDate,
        LocalTime departureTime,
        @Min(1) @Max(8) Short seatsTotal,
        @Size(max = 2000) String notes) {}
