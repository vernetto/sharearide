package com.sharearide.messaging;

import com.sharearide.common.PageResponse;
import com.sharearide.messaging.dto.MessageResponse;
import com.sharearide.messaging.dto.MessageThreadResponse;
import com.sharearide.messaging.dto.SendMessageRequest;
import com.sharearide.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/threads")
public class MessagingController {

    private final MessagingService messagingService;

    public MessagingController(MessagingService messagingService) {
        this.messagingService = messagingService;
    }

    @GetMapping("/mine")
    public PageResponse<MessageThreadResponse> mine(@CurrentUser UUID userId, Pageable pageable) {
        return messagingService.listMine(userId, pageable);
    }

    @GetMapping("/{id}")
    public MessageThreadResponse getThread(@CurrentUser UUID userId, @PathVariable UUID id) {
        return messagingService.getThread(userId, id);
    }

    @GetMapping("/{id}/messages")
    public PageResponse<MessageResponse> messages(@CurrentUser UUID userId, @PathVariable UUID id, Pageable pageable) {
        return messagingService.listMessages(userId, id, pageable);
    }

    @PostMapping("/{id}/messages")
    public MessageResponse send(
            @CurrentUser UUID userId, @PathVariable UUID id, @Valid @RequestBody SendMessageRequest request) {
        return messagingService.sendMessage(userId, id, request.body());
    }

    @PostMapping("/{id}/read")
    public void markRead(@CurrentUser UUID userId, @PathVariable UUID id) {
        messagingService.markRead(userId, id);
    }
}
