package com.sharearide.notification.dto;

import com.sharearide.notification.Notification;
import com.sharearide.notification.NotificationReferenceType;
import com.sharearide.notification.NotificationType;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        NotificationType type,
        NotificationReferenceType referenceType,
        UUID referenceId,
        Map<String, Object> payload,
        boolean read,
        Instant createdAt) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getReferenceType(),
                notification.getReferenceId(),
                notification.getPayload(),
                notification.isRead(),
                notification.getCreatedAt());
    }
}
