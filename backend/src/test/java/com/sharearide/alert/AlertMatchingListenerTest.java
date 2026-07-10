package com.sharearide.alert;

import static org.assertj.core.api.Assertions.assertThat;

import com.sharearide.AbstractIntegrationTest;
import com.sharearide.alert.dto.CreateSavedSearchAlertRequest;
import com.sharearide.alert.dto.SavedSearchAlertResponse;
import com.sharearide.city.City;
import com.sharearide.city.CityRepository;
import com.sharearide.community.Community;
import com.sharearide.community.CommunityMembership;
import com.sharearide.community.CommunityMembershipRepository;
import com.sharearide.community.CommunityRepository;
import com.sharearide.community.CommunityRole;
import com.sharearide.community.CommunityVisibility;
import com.sharearide.email.EmailSender;
import com.sharearide.notification.NotificationService;
import com.sharearide.notification.NotificationType;
import com.sharearide.ride.RideOfferService;
import com.sharearide.ride.dto.CreateRideOfferRequest;
import com.sharearide.user.User;
import com.sharearide.user.UserRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;

class AlertMatchingListenerTest extends AbstractIntegrationTest {

    @Autowired
    private SavedSearchAlertService savedSearchAlertService;

    @Autowired
    private RideOfferService rideOfferService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommunityRepository communityRepository;

    @Autowired
    private CommunityMembershipRepository membershipRepository;

    @Autowired
    private CityRepository cityRepository;

    @MockBean
    private EmailSender emailSender;

    @Test
    void postingAMatchingRideOfferNotifiesTheAlertOwnerButNotTheDriverOrANonMatchingAlert() throws InterruptedException {
        User driver = saveUser("alert-driver", "alert-driver@example.com");
        User watcher = saveUser("alert-watcher", "alert-watcher@example.com");
        User uninterestedWatcher = saveUser("alert-uninterested", "alert-uninterested@example.com");
        Community community = saveCommunity(driver);
        addMembership(community, driver, CommunityRole.OWNER);
        addMembership(community, watcher, CommunityRole.MEMBER);
        addMembership(community, uninterestedWatcher, CommunityRole.MEMBER);

        City aosta = saveCity("Aosta", "IT");
        City lausanne = saveCity("Lausanne", "CH");
        City geneva = saveCity("Geneve", "CH");
        LocalDate departureDate = LocalDate.now().plusDays(6);

        // Matches exactly: watcher wants Aosta -> Lausanne on this date.
        SavedSearchAlertResponse matchingAlert = savedSearchAlertService.create(
                watcher.getId(), community.getId(), new CreateSavedSearchAlertRequest(aosta.getId(), lausanne.getId(), departureDate));
        // Does not match: different destination.
        savedSearchAlertService.create(
                uninterestedWatcher.getId(),
                community.getId(),
                new CreateSavedSearchAlertRequest(aosta.getId(), geneva.getId(), departureDate));
        // The driver also has a matching alert on their own future ride - must not self-notify.
        savedSearchAlertService.create(
                driver.getId(), community.getId(), new CreateSavedSearchAlertRequest(aosta.getId(), lausanne.getId(), departureDate));

        rideOfferService.create(
                driver.getId(),
                community.getId(),
                new CreateRideOfferRequest(aosta.getId(), lausanne.getId(), departureDate, LocalTime.of(17, 0), (short) 2, null));

        var watcherNotifications = pollForNotifications(watcher.getId());
        assertThat(watcherNotifications.content()).hasSize(1);
        assertThat(watcherNotifications.content().get(0).type()).isEqualTo(NotificationType.NEW_MATCHING_RIDE_OFFER);

        assertThat(notificationService.list(driver.getId(), false, PageRequest.of(0, 10)).content()).isEmpty();
        assertThat(notificationService.list(uninterestedWatcher.getId(), false, PageRequest.of(0, 10)).content())
                .isEmpty();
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
        community.setName("Alert Test Community");
        community.setSlug("alert-test-community-" + owner.getGoogleSub());
        community.setVisibility(CommunityVisibility.PRIVATE);
        community.setInviteCode(("A" + owner.getGoogleSub()).toUpperCase());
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

    /** Matching runs through @Async listeners on a background thread, so poll briefly rather than
     * asserting immediately after the triggering call returns. */
    private com.sharearide.common.PageResponse<com.sharearide.notification.dto.NotificationResponse> pollForNotifications(
            java.util.UUID userId) throws InterruptedException {
        for (int attempt = 0; attempt < 50; attempt++) {
            var page = notificationService.list(userId, false, PageRequest.of(0, 10));
            if (!page.content().isEmpty()) {
                return page;
            }
            Thread.sleep(100);
        }
        return notificationService.list(userId, false, PageRequest.of(0, 10));
    }
}
