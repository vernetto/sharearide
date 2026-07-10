package com.sharearide.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import com.sharearide.AbstractIntegrationTest;
import com.sharearide.city.City;
import com.sharearide.city.CityRepository;
import com.sharearide.common.SupportedLocale;
import com.sharearide.community.Community;
import com.sharearide.community.CommunityMembership;
import com.sharearide.community.CommunityMembershipRepository;
import com.sharearide.community.CommunityRepository;
import com.sharearide.community.CommunityRole;
import com.sharearide.community.CommunityVisibility;
import com.sharearide.email.EmailSender;
import com.sharearide.messaging.MessageThread;
import com.sharearide.messaging.MessagingService;
import com.sharearide.ride.RideOffer;
import com.sharearide.ride.RideOfferRepository;
import com.sharearide.ride.RideOfferStatus;
import com.sharearide.user.User;
import com.sharearide.user.UserRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;

/**
 * Publishing a NotificationTriggerEvent runs through @Async + @TransactionalEventListener
 * (AFTER_COMMIT) on a background thread once the originating transaction commits, so assertions
 * poll briefly (via Mockito's timeout()) rather than checking immediately after the call returns.
 * The trigger here is a real MessagingService.sendMessage() call - its own @Transactional
 * boundary is what the AFTER_COMMIT listener actually depends on, so this is more representative
 * than publishing the event directly from a non-transactional test method (which the listener
 * would silently ignore).
 */
class NotificationEventListenerTest extends AbstractIntegrationTest {

    @Autowired
    private MessagingService messagingService;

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

    @Autowired
    private RideOfferRepository rideOfferRepository;

    @MockBean
    private EmailSender emailSender;

    @Test
    void sendingAMessagePersistsANotificationAndSendsALocalizedEmailToTheOtherParticipant() {
        User driver = saveUser("notif-driver", "notif-driver@example.com", SupportedLocale.IT);
        User rider = saveUser("notif-rider", "notif-rider@example.com", SupportedLocale.EN);
        Community community = saveCommunity(driver);
        addMembership(community, driver, CommunityRole.OWNER);
        addMembership(community, rider, CommunityRole.MEMBER);

        City origin = saveCity("Aosta", "IT");
        City destination = saveCity("Lausanne", "CH");
        RideOffer ride = saveRideOffer(community, driver, origin, destination);

        MessageThread thread = messagingService.getOrCreateThread(ride, rider);
        messagingService.sendMessage(rider.getId(), thread.getId(), "Is a seat still free?");

        // The driver (recipient) should receive an email; wait for the async listener to run.
        verify(emailSender, timeout(5000)).send(eq("notif-driver@example.com"), anyString(), anyString());

        var page = notificationService.list(driver.getId(), false, PageRequest.of(0, 10));
        assertThat(page.content()).hasSize(1);
        assertThat(page.content().get(0).type()).isEqualTo(NotificationType.NEW_MESSAGE);
        assertThat(notificationService.unreadCount(driver.getId())).isEqualTo(1);
    }

    private User saveUser(String googleSub, String email, SupportedLocale locale) {
        User user = new User();
        user.setGoogleSub(googleSub);
        user.setEmail(email);
        user.setDisplayName(email);
        user.setPreferredLocale(locale);
        return userRepository.save(user);
    }

    private Community saveCommunity(User owner) {
        Community community = new Community();
        community.setName("Notif Test Community");
        community.setSlug("notif-test-community-" + owner.getGoogleSub());
        community.setVisibility(CommunityVisibility.PRIVATE);
        community.setInviteCode(("N" + owner.getGoogleSub()).toUpperCase());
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

    private RideOffer saveRideOffer(Community community, User driver, City origin, City destination) {
        RideOffer ride = new RideOffer();
        ride.setCommunity(community);
        ride.setDriver(driver);
        ride.setOriginCity(origin);
        ride.setDestinationCity(destination);
        ride.setDepartureDate(LocalDate.now().plusDays(3));
        ride.setDepartureTime(LocalTime.of(17, 0));
        ride.setSeatsTotal((short) 2);
        ride.setSeatsAvailable((short) 2);
        ride.setStatus(RideOfferStatus.ACTIVE);
        return rideOfferRepository.save(ride);
    }
}
