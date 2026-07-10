package com.sharearide;

import static org.assertj.core.api.Assertions.assertThat;

import com.sharearide.alert.SavedSearchAlert;
import com.sharearide.alert.SavedSearchAlertRepository;
import com.sharearide.booking.BookingRequest;
import com.sharearide.booking.BookingRequestRepository;
import com.sharearide.booking.BookingRequestStatus;
import com.sharearide.city.City;
import com.sharearide.city.CityRepository;
import com.sharearide.community.Community;
import com.sharearide.community.CommunityMembership;
import com.sharearide.community.CommunityMembershipRepository;
import com.sharearide.community.CommunityRepository;
import com.sharearide.community.CommunityRole;
import com.sharearide.community.CommunityVisibility;
import com.sharearide.messaging.Message;
import com.sharearide.messaging.MessageRepository;
import com.sharearide.messaging.MessageThread;
import com.sharearide.messaging.MessageThreadRepository;
import com.sharearide.messaging.ThreadParticipant;
import com.sharearide.messaging.ThreadParticipantRepository;
import com.sharearide.notification.Notification;
import com.sharearide.notification.NotificationReferenceType;
import com.sharearide.notification.NotificationRepository;
import com.sharearide.notification.NotificationType;
import com.sharearide.ride.RideOffer;
import com.sharearide.ride.RideOfferRepository;
import com.sharearide.user.User;
import com.sharearide.user.UserRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Exercises every entity against a real Postgres (Testcontainers) instance running the Flyway
 * migration, proving the JPA mappings line up with the schema end to end.
 */
class SchemaIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    UserRepository userRepository;

    @Autowired
    CommunityRepository communityRepository;

    @Autowired
    CommunityMembershipRepository communityMembershipRepository;

    @Autowired
    CityRepository cityRepository;

    @Autowired
    RideOfferRepository rideOfferRepository;

    @Autowired
    BookingRequestRepository bookingRequestRepository;

    @Autowired
    MessageThreadRepository messageThreadRepository;

    @Autowired
    ThreadParticipantRepository threadParticipantRepository;

    @Autowired
    MessageRepository messageRepository;

    @Autowired
    NotificationRepository notificationRepository;

    @Autowired
    SavedSearchAlertRepository savedSearchAlertRepository;

    @Test
    void persistsAndReloadsTheFullDomainGraph() {
        User driver = userRepository.save(newUser("schema-driver-sub", "schema-driver@example.com", "Driver"));
        User rider = userRepository.save(newUser("schema-rider-sub", "schema-rider@example.com", "Rider"));

        Community community = new Community();
        community.setName("Aosta Valley Runners");
        community.setSlug("aosta-valley-runners");
        community.setVisibility(CommunityVisibility.PUBLIC);
        community.setInviteCode("ABC12345");
        community.setCreatedBy(driver);
        community = communityRepository.save(community);

        communityMembershipRepository.save(membership(community, driver, CommunityRole.OWNER));
        communityMembershipRepository.save(membership(community, rider, CommunityRole.MEMBER));
        assertThat(communityMembershipRepository.countByCommunityId(community.getId())).isEqualTo(2);

        City aosta = cityRepository.save(city("Aosta", "IT", "Aosta Valley"));
        City lausanne = cityRepository.save(city("Lausanne", "CH", "Vaud"));

        RideOffer ride = new RideOffer();
        ride.setCommunity(community);
        ride.setDriver(driver);
        ride.setOriginCity(aosta);
        ride.setDestinationCity(lausanne);
        ride.setDepartureDate(LocalDate.of(2026, 7, 21));
        ride.setDepartureTime(LocalTime.of(17, 0));
        ride.setSeatsTotal((short) 2);
        ride.setSeatsAvailable((short) 2);
        ride.setNotes("I am driving from Aosta to Lausanne, 2 seats available");
        ride = rideOfferRepository.save(ride);
        assertThat(ride.isPast()).isFalse();

        BookingRequest booking = new BookingRequest();
        booking.setRideOffer(ride);
        booking.setRequester(rider);
        booking.setSeatsRequested((short) 1);
        booking.setStatus(BookingRequestStatus.PENDING);
        booking = bookingRequestRepository.save(booking);

        MessageThread thread = new MessageThread();
        thread.setRideOffer(ride);
        thread.setInitiator(rider);
        thread.setDriver(driver);
        thread = messageThreadRepository.save(thread);

        threadParticipantRepository.save(participant(thread, driver));
        threadParticipantRepository.save(participant(thread, rider));

        Message message = new Message();
        message.setThread(thread);
        message.setSender(rider);
        message.setBody("Hi, is a seat still available?");
        messageRepository.save(message);

        Notification notification = new Notification();
        notification.setRecipient(driver);
        notification.setType(NotificationType.BOOKING_REQUEST_RECEIVED);
        notification.setReferenceType(NotificationReferenceType.BOOKING_REQUEST);
        notification.setReferenceId(booking.getId());
        notification.setPayload(Map.of("riderName", "Rider", "seatsRequested", 1));
        notificationRepository.save(notification);

        SavedSearchAlert alert = new SavedSearchAlert();
        alert.setUser(rider);
        alert.setCommunity(community);
        alert.setOriginCity(aosta);
        alert.setDestinationCity(lausanne);
        alert.setRideDate(LocalDate.of(2026, 7, 21));
        savedSearchAlertRepository.save(alert);

        assertThat(savedSearchAlertRepository.findMatching(
                        community.getId(), aosta.getId(), lausanne.getId(), LocalDate.of(2026, 7, 21), driver.getId()))
                .hasSize(1);

        assertThat(cityRepository.search("laus", "CH", 5)).extracting(City::getName).contains("Lausanne");

        Notification reloaded = notificationRepository.findById(notification.getId()).orElseThrow();
        assertThat(reloaded.getPayload()).containsEntry("riderName", "Rider");
    }

    private User newUser(String googleSub, String email, String displayName) {
        User user = new User();
        user.setGoogleSub(googleSub);
        user.setEmail(email);
        user.setDisplayName(displayName);
        user.setEmailVerified(true);
        return user;
    }

    private CommunityMembership membership(Community community, User user, CommunityRole role) {
        CommunityMembership membership = new CommunityMembership();
        membership.setCommunity(community);
        membership.setUser(user);
        membership.setRole(role);
        return membership;
    }

    private City city(String name, String country, String region) {
        City city = new City();
        city.setName(name);
        city.setCountry(country);
        city.setRegion(region);
        city.setSearchName(name.toLowerCase());
        return city;
    }

    private ThreadParticipant participant(MessageThread thread, User user) {
        ThreadParticipant participant = new ThreadParticipant();
        participant.setThread(thread);
        participant.setUser(user);
        return participant;
    }
}
