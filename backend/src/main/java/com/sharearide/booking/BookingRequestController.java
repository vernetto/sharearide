package com.sharearide.booking;

import com.sharearide.booking.dto.BookingRequestResponse;
import com.sharearide.booking.dto.CreateBookingRequestRequest;
import com.sharearide.common.PageResponse;
import com.sharearide.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BookingRequestController {

    private final BookingRequestService bookingRequestService;

    public BookingRequestController(BookingRequestService bookingRequestService) {
        this.bookingRequestService = bookingRequestService;
    }

    @PostMapping("/api/ride-offers/{rideOfferId}/booking-requests")
    public BookingRequestResponse create(
            @CurrentUser UUID userId,
            @PathVariable UUID rideOfferId,
            @Valid @RequestBody CreateBookingRequestRequest request) {
        return bookingRequestService.create(userId, rideOfferId, request);
    }

    @GetMapping("/api/ride-offers/{rideOfferId}/booking-requests")
    public List<BookingRequestResponse> listForRide(@CurrentUser UUID userId, @PathVariable UUID rideOfferId) {
        return bookingRequestService.listForRide(userId, rideOfferId);
    }

    @GetMapping("/api/booking-requests/mine")
    public PageResponse<BookingRequestResponse> mine(@CurrentUser UUID userId, Pageable pageable) {
        return bookingRequestService.listMine(userId, pageable);
    }

    @PostMapping("/api/booking-requests/{id}/accept")
    public BookingRequestResponse accept(@CurrentUser UUID userId, @PathVariable UUID id) {
        return bookingRequestService.accept(userId, id);
    }

    @PostMapping("/api/booking-requests/{id}/decline")
    public BookingRequestResponse decline(@CurrentUser UUID userId, @PathVariable UUID id) {
        return bookingRequestService.decline(userId, id);
    }

    @PostMapping("/api/booking-requests/{id}/cancel")
    public void cancel(@CurrentUser UUID userId, @PathVariable UUID id) {
        bookingRequestService.cancel(userId, id);
    }
}
