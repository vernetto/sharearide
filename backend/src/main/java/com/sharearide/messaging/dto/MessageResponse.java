package com.sharearide.messaging.dto;

import com.sharearide.messaging.Message;
import java.time.Instant;
import java.util.UUID;

public record MessageResponse(
        UUID id, UUID threadId, UUID senderId, String senderDisplayName, boolean system, String body, Instant createdAt) {

    public static MessageResponse from(Message message) {
        boolean hasSender = message.getSender() != null;
        return new MessageResponse(
                message.getId(),
                message.getThread().getId(),
                hasSender ? message.getSender().getId() : null,
                hasSender ? message.getSender().getDisplayName() : null,
                message.isSystem(),
                message.getBody(),
                message.getCreatedAt());
    }
}
