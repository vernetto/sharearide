package com.sharearide.email;

import com.sharearide.common.SupportedLocale;
import com.sharearide.notification.NotificationReferenceType;
import com.sharearide.notification.NotificationType;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

/**
 * Renders localized subject/body text for each {@link NotificationType}. Templates are stored as
 * plain "{0}", "{1}"... placeholder strings in the messages_*.properties bundles (see
 * validation.required for the same convention). Substitution is done with a simple string
 * replace rather than {@link java.text.MessageFormat} - MessageFormat treats a bare apostrophe as
 * the start of a quoted literal, which would silently mangle French/Italian text like "d'un" or
 * "l'offre" unless every translator remembered to double every apostrophe.
 */
@Service
public class EmailTemplateService {

    private final MessageSource messageSource;
    private final String frontendBaseUrl;

    public EmailTemplateService(
            MessageSource messageSource, @Value("${app.frontend.base-url}") String frontendBaseUrl) {
        this.messageSource = messageSource;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    public record RenderedEmail(String subject, String body) {}

    public RenderedEmail render(
            NotificationType type,
            SupportedLocale locale,
            String recipientDisplayName,
            NotificationReferenceType referenceType,
            UUID referenceId,
            Map<String, Object> payload) {
        Locale javaLocale = locale.toJavaLocale();
        String key = "email." + type.name().toLowerCase(Locale.ROOT);
        String link = linkFor(referenceType, referenceId, payload);

        String subjectTemplate = rawMessage(key + ".subject", javaLocale);
        String bodyTemplate = rawMessage(key + ".body", javaLocale);
        Object[] args = argsFor(type, recipientDisplayName, payload, link);

        return new RenderedEmail(interpolate(subjectTemplate, args), interpolate(bodyTemplate, args));
    }

    private Object[] argsFor(NotificationType type, String recipientName, Map<String, Object> payload, String link) {
        return switch (type) {
            case NEW_MESSAGE -> new Object[] {
                recipientName, payload.get("senderName"), payload.get("preview"), link
            };
            case BOOKING_REQUEST_RECEIVED -> new Object[] {
                recipientName, payload.get("requesterName"), payload.get("seatsRequested"), link
            };
            case BOOKING_REQUEST_ACCEPTED, BOOKING_REQUEST_DECLINED -> new Object[] {
                recipientName, payload.get("driverName"), link
            };
            case NEW_MATCHING_RIDE_OFFER -> new Object[] {
                recipientName, payload.get("originCity"), payload.get("destinationCity"), payload.get("date"), link
            };
        };
    }

    private String linkFor(NotificationReferenceType referenceType, UUID referenceId, Map<String, Object> payload) {
        return switch (referenceType) {
            case THREAD -> frontendBaseUrl + "/inbox/" + referenceId;
            case BOOKING_REQUEST -> frontendBaseUrl + "/inbox";
            case RIDE_OFFER -> {
                Object communityId = payload.get("communityId");
                yield communityId != null
                        ? frontendBaseUrl + "/communities/" + communityId + "/ride-offers/" + referenceId
                        : frontendBaseUrl;
            }
        };
    }

    private String rawMessage(String code, Locale locale) {
        return messageSource.getMessage(code, null, locale);
    }

    private String interpolate(String template, Object... args) {
        String result = template;
        for (int i = 0; i < args.length; i++) {
            result = result.replace("{" + i + "}", String.valueOf(args[i]));
        }
        return result;
    }
}
