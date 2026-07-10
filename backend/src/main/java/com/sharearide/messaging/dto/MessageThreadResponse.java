package com.sharearide.messaging.dto;

import com.sharearide.messaging.MessageThread;
import com.sharearide.messaging.ThreadStatus;
import com.sharearide.user.User;
import java.time.Instant;
import java.util.UUID;

public record MessageThreadResponse(
        UUID id,
        UUID rideOfferId,
        UUID otherParticipantId,
        String otherParticipantName,
        String otherParticipantAvatarUrl,
        ThreadStatus status,
        Instant lastMessageAt,
        Instant createdAt,
        long unreadCount) {

    public static MessageThreadResponse of(MessageThread thread, UUID currentUserId, long unreadCount) {
        boolean iAmInitiator = thread.getInitiator().getId().equals(currentUserId);
        User other = iAmInitiator ? thread.getDriver() : thread.getInitiator();
        return new MessageThreadResponse(
                thread.getId(),
                thread.getRideOffer().getId(),
                other.getId(),
                other.getDisplayName(),
                other.getAvatarUrl(),
                thread.getStatus(),
                thread.getLastMessageAt(),
                thread.getCreatedAt(),
                unreadCount);
    }
}
