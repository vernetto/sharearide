package com.sharearide.alert;

import com.sharearide.event.NotificationTriggerEvent;
import com.sharearide.event.RideOfferCreatedEvent;
import com.sharearide.notification.NotificationReferenceType;
import com.sharearide.notification.NotificationType;
import com.sharearide.ride.RideOffer;
import com.sharearide.ride.RideOfferRepository;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Reacts to every new ride offer by checking it against active saved search alerts in the same
 * community and firing a {@link NotificationTriggerEvent} per match. Runs {@code AFTER_COMMIT}
 * (the ride offer must be durable before we search against it) and {@code @Async} so posting a
 * ride never waits on this. Its own {@code @Transactional} keeps the Hibernate session open long
 * enough to read the ride's lazy associations (origin/destination city names, community id).
 *
 * <p>Known gap (accepted at MVP scale, same tradeoff as the rest of the notification pipeline):
 * no outbox/durability - a crash between the ride offer's commit and this listener finishing could
 * silently skip a match. There is also no de-duplication or bulk-send optimization if a community
 * has many saved alerts; each match is a separate downstream event.
 */
@Component
public class AlertMatchingListener {

    private static final Logger log = LoggerFactory.getLogger(AlertMatchingListener.class);

    private final RideOfferRepository rideOfferRepository;
    private final SavedSearchAlertRepository savedSearchAlertRepository;
    private final ApplicationEventPublisher eventPublisher;

    public AlertMatchingListener(
            RideOfferRepository rideOfferRepository,
            SavedSearchAlertRepository savedSearchAlertRepository,
            ApplicationEventPublisher eventPublisher) {
        this.rideOfferRepository = rideOfferRepository;
        this.savedSearchAlertRepository = savedSearchAlertRepository;
        this.eventPublisher = eventPublisher;
    }

    @Async
    @Transactional(readOnly = true, propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRideOfferCreated(RideOfferCreatedEvent event) {
        RideOffer ride = rideOfferRepository.findById(event.rideOfferId()).orElse(null);
        if (ride == null) {
            return;
        }

        List<SavedSearchAlert> matches = savedSearchAlertRepository.findMatching(
                ride.getCommunity().getId(),
                ride.getOriginCity().getId(),
                ride.getDestinationCity().getId(),
                ride.getDepartureDate(),
                ride.getDriver().getId());

        for (SavedSearchAlert alert : matches) {
            try {
                eventPublisher.publishEvent(new NotificationTriggerEvent(
                        alert.getUser().getId(),
                        NotificationType.NEW_MATCHING_RIDE_OFFER,
                        NotificationReferenceType.RIDE_OFFER,
                        ride.getId(),
                        Map.of(
                                "originCity", ride.getOriginCity().getName(),
                                "destinationCity", ride.getDestinationCity().getName(),
                                "date", ride.getDepartureDate().toString(),
                                "communityId", ride.getCommunity().getId())));
            } catch (Exception e) {
                log.error("Failed to publish alert-match notification for alert {}", alert.getId(), e);
            }
        }
    }
}
