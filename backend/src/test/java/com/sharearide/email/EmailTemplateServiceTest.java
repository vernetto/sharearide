package com.sharearide.email;

import static org.assertj.core.api.Assertions.assertThat;

import com.sharearide.common.SupportedLocale;
import com.sharearide.notification.NotificationReferenceType;
import com.sharearide.notification.NotificationType;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;

class EmailTemplateServiceTest {

    private final ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();

    {
        messageSource.setBasenames("messages/messages");
        messageSource.setDefaultEncoding("UTF-8");
    }

    private final EmailTemplateService service = new EmailTemplateService(messageSource, "http://localhost:5173");

    @Test
    void rendersEnglishNewMessageEmailWithInterpolatedFieldsAndLink() {
        UUID threadId = UUID.randomUUID();
        var rendered = service.render(
                NotificationType.NEW_MESSAGE,
                SupportedLocale.EN,
                "Alice",
                NotificationReferenceType.THREAD,
                threadId,
                Map.of("senderName", "Bob", "preview", "Is a seat still free?"));

        assertThat(rendered.subject()).isEqualTo("New message on ShareARide");
        assertThat(rendered.body())
                .contains("Hi Alice")
                .contains("Bob sent you a message")
                .contains("Is a seat still free?")
                .contains("http://localhost:5173/inbox/" + threadId);
    }

    @Test
    void rendersFrenchTemplateWithoutMangingApostrophes() {
        UUID rideId = UUID.randomUUID();
        UUID communityId = UUID.randomUUID();
        var rendered = service.render(
                NotificationType.NEW_MATCHING_RIDE_OFFER,
                SupportedLocale.FR,
                "Alice",
                NotificationReferenceType.RIDE_OFFER,
                rideId,
                Map.of(
                        "originCity", "Aoste",
                        "destinationCity", "Lausanne",
                        "date", "21/07/2026",
                        "communityId", communityId));

        // A naive java.text.MessageFormat substitution would swallow everything after the first
        // bare apostrophe in "vient d'être publié" - this asserts the literal text survives intact.
        assertThat(rendered.body())
                .contains("vient d'être publié")
                .contains("de Aoste à Lausanne")
                .contains("http://localhost:5173/communities/" + communityId + "/ride-offers/" + rideId);
    }

    @Test
    void bookingRequestReceivedIncludesSeatsRequestedAndInboxLink() {
        UUID bookingId = UUID.randomUUID();
        var rendered = service.render(
                NotificationType.BOOKING_REQUEST_RECEIVED,
                SupportedLocale.DE,
                "Driver",
                NotificationReferenceType.BOOKING_REQUEST,
                bookingId,
                Map.of("requesterName", "Rider", "seatsRequested", 2));

        assertThat(rendered.subject()).isEqualTo("Neue Mitfahranfrage auf ShareARide");
        assertThat(rendered.body()).contains("Rider").contains("2 Sitzplatz").contains("http://localhost:5173/inbox");
    }
}
