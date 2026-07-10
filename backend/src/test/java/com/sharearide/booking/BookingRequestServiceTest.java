package com.sharearide.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sharearide.AbstractIntegrationTest;
import com.sharearide.booking.dto.BookingRequestResponse;
import com.sharearide.booking.dto.CreateBookingRequestRequest;
import com.sharearide.city.City;
import com.sharearide.city.CityRepository;
import com.sharearide.common.exception.ConflictException;
import com.sharearide.common.exception.ForbiddenException;
import com.sharearide.community.Community;
import com.sharearide.community.CommunityMembership;
import com.sharearide.community.CommunityMembershipRepository;
import com.sharearide.community.CommunityRepository;
import com.sharearide.community.CommunityRole;
import com.sharearide.community.CommunityVisibility;
import com.sharearide.messaging.MessagingService;
import com.sharearide.messaging.dto.MessageThreadResponse;
import com.sharearide.ride.RideOfferRepository;
import com.sharearide.ride.RideOfferService;
import com.sharearide.ride.dto.CreateRideOfferRequest;
import com.sharearide.ride.dto.RideOfferResponse;
import com.sharearide.user.User;
import com.sharearide.user.UserRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

class BookingRequestServiceTest extends AbstractIntegrationTest {

    @Autowired
    private BookingRequestService bookingRequestService;

    @Autowired
    private RideOfferService rideOfferService;

    @Autowired
    private RideOfferRepository rideOfferRepository;

    @Autowired
    private MessagingService messagingService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommunityRepository communityRepository;

    @Autowired
    private CommunityMembershipRepository membershipRepository;

    @Autowired
    private CityRepository cityRepository;

    @Test
    void requesterBooksASeatDriverAcceptsAndSeatsDecrementWithChatThreadCreated() {
        User driver = saveUser("driver-book", "driver-book@example.com");
        User rider = saveUser("rider-book", "rider-book@example.com");
        Community community = saveCommunity(driver);
        addMembership(community, driver, CommunityRole.OWNER);
        addMembership(community, rider, CommunityRole.MEMBER);

        City origin = saveCity("Aosta", "IT");
        City destination = saveCity("Lausanne", "CH");
        RideOfferResponse ride = rideOfferService.create(
                driver.getId(),
                community.getId(),
                new CreateRideOfferRequest(
                        origin.getId(), destination.getId(), LocalDate.now().plusDays(4), LocalTime.of(17, 0), (short) 2, null));

        BookingRequestResponse booking = bookingRequestService.create(
                rider.getId(), ride.id(), new CreateBookingRequestRequest((short) 1, "Can I join?"));
        assertThat(booking.status()).isEqualTo(BookingRequestStatus.PENDING);
        assertThat(booking.threadId()).isNotNull();

        // The driver should see the request and an unread message/system-note in the thread.
        assertThat(bookingRequestService.listForRide(driver.getId(), ride.id())).hasSize(1);
        MessageThreadResponse driverThreadView = messagingService.getThread(driver.getId(), booking.threadId());
        assertThat(driverThreadView.unreadCount()).isGreaterThanOrEqualTo(2); // system note + rider's message

        BookingRequestResponse accepted = bookingRequestService.accept(driver.getId(), booking.id());
        assertThat(accepted.status()).isEqualTo(BookingRequestStatus.ACCEPTED);

        RideOfferResponse afterAccept = rideOfferService.getById(driver.getId(), ride.id());
        assertThat(afterAccept.seatsAvailable()).isEqualTo(1);
    }

    @Test
    void driverCannotBookTheirOwnRideAndOnlyDriverCanAccept() {
        User driver = saveUser("driver-4", "driver4@example.com");
        User rider = saveUser("rider-4", "rider4@example.com");
        Community community = saveCommunity(driver);
        addMembership(community, driver, CommunityRole.OWNER);
        addMembership(community, rider, CommunityRole.MEMBER);

        City origin = saveCity("Torino", "IT");
        City destination = saveCity("Geneve", "CH");
        RideOfferResponse ride = rideOfferService.create(
                driver.getId(),
                community.getId(),
                new CreateRideOfferRequest(
                        origin.getId(), destination.getId(), LocalDate.now().plusDays(2), LocalTime.of(9, 0), (short) 3, null));

        assertThatThrownBy(() -> bookingRequestService.create(
                        driver.getId(), ride.id(), new CreateBookingRequestRequest((short) 1, null)))
                .isInstanceOf(com.sharearide.common.exception.BadRequestException.class);

        BookingRequestResponse booking = bookingRequestService.create(
                rider.getId(), ride.id(), new CreateBookingRequestRequest((short) 1, null));

        assertThatThrownBy(() -> bookingRequestService.accept(rider.getId(), booking.id()))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void cancellingAnAcceptedBookingRestoresTheSeat() {
        User driver = saveUser("driver-5", "driver5@example.com");
        User rider = saveUser("rider-5", "rider5@example.com");
        Community community = saveCommunity(driver);
        addMembership(community, driver, CommunityRole.OWNER);
        addMembership(community, rider, CommunityRole.MEMBER);

        City origin = saveCity("Sion", "CH");
        City destination = saveCity("Milano", "IT");
        RideOfferResponse ride = rideOfferService.create(
                driver.getId(),
                community.getId(),
                new CreateRideOfferRequest(
                        origin.getId(), destination.getId(), LocalDate.now().plusDays(1), LocalTime.of(8, 0), (short) 2, null));

        BookingRequestResponse booking = bookingRequestService.create(
                rider.getId(), ride.id(), new CreateBookingRequestRequest((short) 2, null));
        bookingRequestService.accept(driver.getId(), booking.id());
        assertThat(rideOfferService.getById(driver.getId(), ride.id()).seatsAvailable()).isZero();

        bookingRequestService.cancel(rider.getId(), booking.id());
        assertThat(rideOfferService.getById(driver.getId(), ride.id()).seatsAvailable()).isEqualTo(2);

        assertThatThrownBy(() -> bookingRequestService.cancel(rider.getId(), booking.id()))
                .isInstanceOf(ConflictException.class);
    }

    private User saveUser(String googleSub, String email) {
        User user = new User();
        user.setGoogleSub(googleSub);
        user.setEmail(email);
        user.setDisplayName(email);
        return userRepository.save(user);
    }

    private Community saveCommunity(User owner) {
        Community community = new Community();
        community.setName("Test Community " + owner.getEmail());
        community.setSlug("test-community-booking-" + owner.getGoogleSub());
        community.setVisibility(CommunityVisibility.PRIVATE);
        community.setInviteCode(("B" + owner.getGoogleSub()).toUpperCase());
        community.setCreatedBy(owner);
        return communityRepository.save(community);
    }

    private void addMembership(Community community, User user, CommunityRole role) {
        CommunityMembership membership = new CommunityMembership();
        membership.setCommunity(community);
        membership.setUser(user);
        membership.setRole(role);
        membership.setJoinedAt(Instant.now());
        membershipRepository.save(membership);
    }

    private City saveCity(String name, String country) {
        City city = new City();
        city.setName(name);
        city.setCountry(country);
        city.setRegion("test-region");
        city.setSearchName(name.toLowerCase());
        return cityRepository.save(city);
    }
}
