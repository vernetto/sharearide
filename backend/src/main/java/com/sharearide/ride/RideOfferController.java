package com.sharearide.ride;

import com.sharearide.common.PageResponse;
import com.sharearide.ride.dto.CreateRideOfferRequest;
import com.sharearide.ride.dto.RideOfferResponse;
import com.sharearide.ride.dto.UpdateRideOfferRequest;
import com.sharearide.security.CurrentUser;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RideOfferController {

    private final RideOfferService rideOfferService;

    public RideOfferController(RideOfferService rideOfferService) {
        this.rideOfferService = rideOfferService;
    }

    @PostMapping("/api/communities/{communityId}/ride-offers")
    public RideOfferResponse create(
            @CurrentUser UUID userId,
            @PathVariable UUID communityId,
            @Valid @RequestBody CreateRideOfferRequest request) {
        return rideOfferService.create(userId, communityId, request);
    }

    @GetMapping("/api/communities/{communityId}/ride-offers")
    public PageResponse<RideOfferResponse> list(
            @CurrentUser UUID userId,
            @PathVariable UUID communityId,
            @RequestParam(required = false) UUID originCityId,
            @RequestParam(required = false) UUID destinationCityId,
            @RequestParam(required = false) LocalDate date,
            @RequestParam(defaultValue = "false") boolean includePast,
            Pageable pageable) {
        return rideOfferService.list(userId, communityId, originCityId, destinationCityId, date, includePast, pageable);
    }

    @GetMapping("/api/ride-offers/{id}")
    public RideOfferResponse getById(@CurrentUser UUID userId, @PathVariable UUID id) {
        return rideOfferService.getById(userId, id);
    }

    @PatchMapping("/api/ride-offers/{id}")
    public RideOfferResponse update(
            @CurrentUser UUID userId, @PathVariable UUID id, @Valid @RequestBody UpdateRideOfferRequest request) {
        return rideOfferService.update(userId, id, request);
    }

    @DeleteMapping("/api/ride-offers/{id}")
    public void cancel(@CurrentUser UUID userId, @PathVariable UUID id) {
        rideOfferService.cancel(userId, id);
    }
}
