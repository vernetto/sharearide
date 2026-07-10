package com.sharearide.ride;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sharearide.AbstractIntegrationTest;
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
import com.sharearide.ride.dto.CreateRideOfferRequest;
import com.sharearide.ride.dto.RideOfferResponse;
import com.sharearide.ride.dto.UpdateRideOfferRequest;
import com.sharearide.user.User;
import com.sharearide.user.UserRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

class RideOfferServiceTest extends AbstractIntegrationTest {

    @Autowired
    private RideOfferService rideOfferService;

    @Autowired
    private RideOfferRepository rideOfferRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommunityRepository communityRepository;

    @Autowired
    private CommunityMembershipRepository membershipRepository;

    @Autowired
    private CityRepository cityRepository;

    @Test
    void driverPostsARideAndAMemberFindsItByFilterButAnOutsiderCannot() {
        User driver = saveUser("driver-ride", "driver-ride@example.com");
        User member = saveUser("member-ride", "member-ride@example.com");
        User outsider = saveUser("outsider-ride", "outsider-ride@example.com");

        Community community = saveCommunity(driver);
        addMembership(community, driver, CommunityRole.OWNER);
        addMembership(community, member, CommunityRole.MEMBER);

        City aosta = saveCity("Aosta", "IT");
        City lausanne = saveCity("Lausanne", "CH");

        LocalDate departureDate = LocalDate.now().plusDays(5);
        RideOfferResponse created = rideOfferService.create(
                driver.getId(),
                community.getId(),
                new CreateRideOfferRequest(aosta.getId(), lausanne.getId(), departureDate, LocalTime.of(17, 0), (short) 2, "2 seats"));

        assertThat(created.seatsAvailable()).isEqualTo(2);
        assertThat(created.driver().id()).isEqualTo(driver.getId());

        var page = rideOfferService.list(
                member.getId(), community.getId(), aosta.getId(), lausanne.getId(), departureDate, false, PageRequest.of(0, 10));
        assertThat(page.content()).extracting(RideOfferResponse::id).containsExactly(created.id());

        assertThatThrownBy(() -> rideOfferService.list(
                        outsider.getId(), community.getId(), null, null, null, false, PageRequest.of(0, 10)))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void onlyTheDriverCanUpdateOrCancelTheirRideOffer() {
        User driver = saveUser("driver-2", "driver2@example.com");
        User member = saveUser("member-2", "member2@example.com");
        Community community = saveCommunity(driver);
        addMembership(community, driver, CommunityRole.OWNER);
        addMembership(community, member, CommunityRole.MEMBER);

        City origin = saveCity("Torino", "IT");
        City destination = saveCity("Geneve", "CH");

        RideOfferResponse ride = rideOfferService.create(
                driver.getId(),
                community.getId(),
                new CreateRideOfferRequest(
                        origin.getId(), destination.getId(), LocalDate.now().plusDays(3), LocalTime.of(9, 0), (short) 3, null));

        assertThatThrownBy(() -> rideOfferService.update(
                        member.getId(), ride.id(), new UpdateRideOfferRequest(null, null, (short) 4, null)))
                .isInstanceOf(ForbiddenException.class);

        RideOfferResponse updated =
                rideOfferService.update(driver.getId(), ride.id(), new UpdateRideOfferRequest(null, null, (short) 4, "updated notes"));
        assertThat(updated.seatsTotal()).isEqualTo(4);
        assertThat(updated.seatsAvailable()).isEqualTo(4);
        assertThat(updated.notes()).isEqualTo("updated notes");

        rideOfferService.cancel(driver.getId(), ride.id());
        assertThat(rideOfferService.getById(driver.getId(), ride.id()).status()).isEqualTo(RideOfferStatus.CANCELLED);
    }

    @Test
    void cannotReduceSeatsBelowTheNumberAlreadyBooked() {
        User driver = saveUser("driver-3", "driver3@example.com");
        Community community = saveCommunity(driver);
        addMembership(community, driver, CommunityRole.OWNER);

        City origin = saveCity("Sion", "CH");
        City destination = saveCity("Milano", "IT");

        RideOfferResponse ride = rideOfferService.create(
                driver.getId(),
                community.getId(),
                new CreateRideOfferRequest(
                        origin.getId(), destination.getId(), LocalDate.now().plusDays(2), LocalTime.of(8, 0), (short) 3, null));

        // Simulate 2 of the 3 seats already booked (booking flow lands in a later task).
        RideOffer entity = rideOfferRepository.findById(ride.id()).orElseThrow();
        entity.setSeatsAvailable((short) 1);
        rideOfferRepository.save(entity);

        assertThatThrownBy(() -> rideOfferService.update(
                        driver.getId(), ride.id(), new UpdateRideOfferRequest(null, null, (short) 1, null)))
                .isInstanceOf(ConflictException.class);

        RideOfferResponse updated =
                rideOfferService.update(driver.getId(), ride.id(), new UpdateRideOfferRequest(null, null, (short) 2, null));
        assertThat(updated.seatsTotal()).isEqualTo(2);
        assertThat(updated.seatsAvailable()).isEqualTo(0);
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
        community.setSlug("test-community-" + owner.getGoogleSub());
        community.setVisibility(CommunityVisibility.PRIVATE);
        community.setInviteCode(owner.getGoogleSub().toUpperCase());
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
