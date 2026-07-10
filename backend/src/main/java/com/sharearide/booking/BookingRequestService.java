package com.sharearide.booking;

import com.sharearide.booking.dto.BookingRequestResponse;
import com.sharearide.booking.dto.CreateBookingRequestRequest;
import com.sharearide.common.PageResponse;
import com.sharearide.common.exception.BadRequestException;
import com.sharearide.common.exception.ConflictException;
import com.sharearide.common.exception.ForbiddenException;
import com.sharearide.common.exception.NotFoundException;
import com.sharearide.community.CommunityMembershipRepository;
import com.sharearide.event.NotificationTriggerEvent;
import com.sharearide.messaging.MessageThread;
import com.sharearide.messaging.MessagingService;
import com.sharearide.notification.NotificationReferenceType;
import com.sharearide.notification.NotificationType;
import com.sharearide.ride.RideOffer;
import com.sharearide.ride.RideOfferRepository;
import com.sharearide.ride.RideOfferStatus;
import com.sharearide.user.User;
import com.sharearide.user.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingRequestService {

    private final BookingRequestRepository bookingRequestRepository;
    private final RideOfferRepository rideOfferRepository;
    private final CommunityMembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final MessagingService messagingService;
    private final ApplicationEventPublisher eventPublisher;

    public BookingRequestService(
            BookingRequestRepository bookingRequestRepository,
            RideOfferRepository rideOfferRepository,
            CommunityMembershipRepository membershipRepository,
            UserRepository userRepository,
            MessagingService messagingService,
            ApplicationEventPublisher eventPublisher) {
        this.bookingRequestRepository = bookingRequestRepository;
        this.rideOfferRepository = rideOfferRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.messagingService = messagingService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public BookingRequestResponse create(UUID userId, UUID rideOfferId, CreateBookingRequestRequest request) {
        RideOffer ride = requireRideOffer(rideOfferId);
        if (ride.getStatus() != RideOfferStatus.ACTIVE || ride.isPast()) {
            throw new ConflictException("This ride offer is no longer accepting requests");
        }
        if (ride.getDriver().getId().equals(userId)) {
            throw new BadRequestException("You cannot request a seat on your own ride offer");
        }
        if (!membershipRepository.existsByCommunityIdAndUserId(ride.getCommunity().getId(), userId)) {
            throw new ForbiddenException("You must be a member of this community");
        }
        if (request.seatsRequested() > ride.getSeatsAvailable()) {
            throw new ConflictException("Not enough seats available");
        }
        if (bookingRequestRepository
                .findByRideOfferIdAndRequesterIdAndStatus(rideOfferId, userId, BookingRequestStatus.PENDING)
                .isPresent()) {
            throw new ConflictException("You already have a pending request for this ride offer");
        }

        User requester = userRepository.getReferenceById(userId);

        BookingRequest booking = new BookingRequest();
        booking.setRideOffer(ride);
        booking.setRequester(requester);
        booking.setSeatsRequested(request.seatsRequested());
        booking = bookingRequestRepository.save(booking);

        MessageThread thread = messagingService.getOrCreateThread(ride, requester);
        messagingService.postSystemMessage(
                thread, requester.getDisplayName() + " requested " + request.seatsRequested() + " seat(s).");
        if (request.message() != null && !request.message().isBlank()) {
            messagingService.sendMessage(userId, thread.getId(), request.message());
        }

        eventPublisher.publishEvent(new NotificationTriggerEvent(
                ride.getDriver().getId(),
                NotificationType.BOOKING_REQUEST_RECEIVED,
                NotificationReferenceType.BOOKING_REQUEST,
                booking.getId(),
                Map.of("requesterName", requester.getDisplayName(), "seatsRequested", (int) request.seatsRequested())));

        return BookingRequestResponse.of(booking, thread.getId());
    }

    @Transactional(readOnly = true)
    public List<BookingRequestResponse> listForRide(UUID userId, UUID rideOfferId) {
        RideOffer ride = requireRideOffer(rideOfferId);
        if (!ride.getDriver().getId().equals(userId)) {
            throw new ForbiddenException("Only the driver can view requests for this ride offer");
        }
        return bookingRequestRepository.findByRideOfferId(rideOfferId).stream()
                .map(booking -> BookingRequestResponse.of(booking, threadIdFor(booking)))
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingRequestResponse> listMine(UUID userId, Pageable pageable) {
        return PageResponse.of(
                bookingRequestRepository.findByRequesterId(userId, pageable),
                booking -> BookingRequestResponse.of(booking, threadIdFor(booking)));
    }

    @Transactional
    public BookingRequestResponse accept(UUID userId, UUID bookingRequestId) {
        BookingRequest booking = requirePending(bookingRequestId);
        RideOffer ride = booking.getRideOffer();
        requireDriver(ride, userId);
        if (booking.getSeatsRequested() > ride.getSeatsAvailable()) {
            throw new ConflictException("Not enough seats available to accept this request");
        }

        ride.setSeatsAvailable((short) (ride.getSeatsAvailable() - booking.getSeatsRequested()));
        rideOfferRepository.save(ride);

        booking.setStatus(BookingRequestStatus.ACCEPTED);
        booking.setRespondedAt(Instant.now());
        booking = bookingRequestRepository.save(booking);

        MessageThread thread = messagingService.getOrCreateThread(ride, booking.getRequester());
        messagingService.postSystemMessage(thread, "Booking request accepted.");

        eventPublisher.publishEvent(new NotificationTriggerEvent(
                booking.getRequester().getId(),
                NotificationType.BOOKING_REQUEST_ACCEPTED,
                NotificationReferenceType.BOOKING_REQUEST,
                booking.getId(),
                Map.of("driverName", ride.getDriver().getDisplayName())));

        return BookingRequestResponse.of(booking, thread.getId());
    }

    @Transactional
    public BookingRequestResponse decline(UUID userId, UUID bookingRequestId) {
        BookingRequest booking = requirePending(bookingRequestId);
        RideOffer ride = booking.getRideOffer();
        requireDriver(ride, userId);

        booking.setStatus(BookingRequestStatus.DECLINED);
        booking.setRespondedAt(Instant.now());
        booking = bookingRequestRepository.save(booking);

        MessageThread thread = messagingService.getOrCreateThread(ride, booking.getRequester());
        messagingService.postSystemMessage(thread, "Booking request declined.");

        eventPublisher.publishEvent(new NotificationTriggerEvent(
                booking.getRequester().getId(),
                NotificationType.BOOKING_REQUEST_DECLINED,
                NotificationReferenceType.BOOKING_REQUEST,
                booking.getId(),
                Map.of("driverName", ride.getDriver().getDisplayName())));

        return BookingRequestResponse.of(booking, thread.getId());
    }

    @Transactional
    public void cancel(UUID userId, UUID bookingRequestId) {
        BookingRequest booking = bookingRequestRepository
                .findById(bookingRequestId)
                .orElseThrow(() -> new NotFoundException("Booking request not found"));
        if (!booking.getRequester().getId().equals(userId)) {
            throw new ForbiddenException("Only the requester can cancel this booking request");
        }
        if (booking.getStatus() != BookingRequestStatus.PENDING && booking.getStatus() != BookingRequestStatus.ACCEPTED) {
            throw new ConflictException("This booking request can no longer be cancelled");
        }

        RideOffer ride = booking.getRideOffer();
        if (booking.getStatus() == BookingRequestStatus.ACCEPTED) {
            ride.setSeatsAvailable((short) (ride.getSeatsAvailable() + booking.getSeatsRequested()));
            rideOfferRepository.save(ride);
        }

        booking.setStatus(BookingRequestStatus.CANCELLED);
        booking.setRespondedAt(Instant.now());
        bookingRequestRepository.save(booking);

        MessageThread thread = messagingService.getOrCreateThread(ride, booking.getRequester());
        messagingService.postSystemMessage(
                thread, booking.getRequester().getDisplayName() + " cancelled their booking request.");
    }

    private UUID threadIdFor(BookingRequest booking) {
        return messagingService
                .getOrCreateThread(booking.getRideOffer(), booking.getRequester())
                .getId();
    }

    private RideOffer requireRideOffer(UUID id) {
        return rideOfferRepository.findById(id).orElseThrow(() -> new NotFoundException("Ride offer not found"));
    }

    private BookingRequest requirePending(UUID id) {
        BookingRequest booking =
                bookingRequestRepository.findById(id).orElseThrow(() -> new NotFoundException("Booking request not found"));
        if (booking.getStatus() != BookingRequestStatus.PENDING) {
            throw new ConflictException("This booking request has already been responded to");
        }
        return booking;
    }

    private void requireDriver(RideOffer ride, UUID userId) {
        if (!ride.getDriver().getId().equals(userId)) {
            throw new ForbiddenException("Only the driver can respond to this booking request");
        }
    }
}
