package com.sharearide.booking.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateBookingRequestRequest(
        @NotNull(message = "{validation.required}") @Min(1) @Max(8) Short seatsRequested,
        @Size(max = 2000) String message) {}
