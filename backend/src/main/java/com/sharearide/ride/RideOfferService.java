package com.sharearide.ride;

import com.sharearide.city.City;
import com.sharearide.city.CityRepository;
import com.sharearide.common.PageResponse;
import com.sharearide.common.exception.BadRequestException;
import com.sharearide.common.exception.ConflictException;
import com.sharearide.common.exception.ForbiddenException;
import com.sharearide.common.exception.NotFoundException;
import com.sharearide.community.CommunityMembershipRepository;
import com.sharearide.community.CommunityRepository;
import com.sharearide.event.RideOfferCreatedEvent;
import com.sharearide.ride.dto.CreateRideOfferRequest;
import com.sharearide.ride.dto.RideOfferResponse;
import com.sharearide.ride.dto.UpdateRideOfferRequest;
import com.sharearide.user.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RideOfferService {

    private final RideOfferRepository rideOfferRepository;
    private final CommunityRepository communityRepository;
    private final CommunityMembershipRepository membershipRepository;
    private final CityRepository cityRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    public RideOfferService(
            RideOfferRepository rideOfferRepository,
            CommunityRepository communityRepository,
            CommunityMembershipRepository membershipRepository,
            CityRepository cityRepository,
            UserRepository userRepository,
            ApplicationEventPublisher eventPublisher) {
        this.rideOfferRepository = rideOfferRepository;
        this.communityRepository = communityRepository;
        this.membershipRepository = membershipRepository;
        this.cityRepository = cityRepository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public RideOfferResponse create(UUID userId, UUID communityId, CreateRideOfferRequest request) {
        requireMembership(communityId, userId);

        City origin = requireCity(request.originCityId());
        City destination = requireCity(request.destinationCityId());
        if (origin.getId().equals(destination.getId())) {
            throw new BadRequestException("Origin and destination must be different cities");
        }
        if (request.departureDate().isEqual(LocalDate.now())
                && request.departureTime().isBefore(LocalDateTime.now().toLocalTime())) {
            throw new BadRequestException("Departure time cannot be in the past");
        }

        RideOffer ride = new RideOffer();
        ride.setCommunity(communityRepository.getReferenceById(communityId));
        ride.setDriver(userRepository.getReferenceById(userId));
        ride.setOriginCity(origin);
        ride.setDestinationCity(destination);
        ride.setDepartureDate(request.departureDate());
        ride.setDepartureTime(request.departureTime());
        ride.setSeatsTotal(request.seatsTotal());
        ride.setSeatsAvailable(request.seatsTotal());
        ride.setNotes(request.notes());
        ride = rideOfferRepository.save(ride);

        eventPublisher.publishEvent(new RideOfferCreatedEvent(ride.getId()));

        return RideOfferResponse.from(ride);
    }

    @Transactional(readOnly = true)
    public PageResponse<RideOfferResponse> list(
            UUID userId,
            UUID communityId,
            UUID originCityId,
            UUID destinationCityId,
            LocalDate date,
            boolean includePast,
            Pageable pageable) {
        requireMembership(communityId, userId);
        var spec = RideOfferSpecifications.filter(communityId, originCityId, destinationCityId, date, includePast);
        return PageResponse.of(rideOfferRepository.findAll(spec, pageable), RideOfferResponse::from);
    }

    @Transactional(readOnly = true)
    public RideOfferResponse getById(UUID userId, UUID rideOfferId) {
        RideOffer ride = requireRideOffer(rideOfferId);
        requireMembership(ride.getCommunity().getId(), userId);
        return RideOfferResponse.from(ride);
    }

    @Transactional
    public RideOfferResponse update(UUID userId, UUID rideOfferId, UpdateRideOfferRequest request) {
        RideOffer ride = requireRideOffer(rideOfferId);
        requireDriver(ride, userId);

        if (request.departureDate() != null) {
            ride.setDepartureDate(request.departureDate());
        }
        if (request.departureTime() != null) {
            ride.setDepartureTime(request.departureTime());
        }
        if (request.notes() != null) {
            ride.setNotes(request.notes());
        }
        if (request.seatsTotal() != null) {
            short seatsBooked = (short) (ride.getSeatsTotal() - ride.getSeatsAvailable());
            if (request.seatsTotal() < seatsBooked) {
                throw new ConflictException("Cannot reduce seats below the number already booked");
            }
            ride.setSeatsTotal(request.seatsTotal());
            ride.setSeatsAvailable((short) (request.seatsTotal() - seatsBooked));
        }
        return RideOfferResponse.from(rideOfferRepository.save(ride));
    }

    @Transactional
    public void cancel(UUID userId, UUID rideOfferId) {
        RideOffer ride = requireRideOffer(rideOfferId);
        requireDriver(ride, userId);
        ride.setStatus(RideOfferStatus.CANCELLED);
        rideOfferRepository.save(ride);
    }

    private City requireCity(UUID cityId) {
        return cityRepository.findById(cityId).orElseThrow(() -> new NotFoundException("City not found"));
    }

    private RideOffer requireRideOffer(UUID id) {
        return rideOfferRepository.findById(id).orElseThrow(() -> new NotFoundException("Ride offer not found"));
    }

    private void requireDriver(RideOffer ride, UUID userId) {
        if (!ride.getDriver().getId().equals(userId)) {
            throw new ForbiddenException("Only the driver can modify this ride offer");
        }
    }

    private void requireMembership(UUID communityId, UUID userId) {
        if (!membershipRepository.existsByCommunityIdAndUserId(communityId, userId)) {
            throw new ForbiddenException("You must be a member of this community");
        }
    }
}
