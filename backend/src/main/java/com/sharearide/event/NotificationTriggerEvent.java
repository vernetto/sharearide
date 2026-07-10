package com.sharearide.event;

import com.sharearide.notification.NotificationReferenceType;
import com.sharearide.notification.NotificationType;
import java.util.Map;
import java.util.UUID;

/**
 * Published by any domain service whenever a user should be notified (in-app + email). A single
 * {@code NotificationEventListener} (see the notification package) consumes this uniformly, so
 * individual domain services never need to know how notifications are persisted or delivered.
 */
public record NotificationTriggerEvent(
        UUID recipientUserId,
        NotificationType type,
        NotificationReferenceType referenceType,
        UUID referenceId,
        Map<String, Object> payload) {}
