package com.sharearide.notification;

import com.sharearide.common.PageResponse;
import com.sharearide.notification.dto.NotificationResponse;
import com.sharearide.security.CurrentUser;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public PageResponse<NotificationResponse> list(
            @CurrentUser UUID userId, @RequestParam(defaultValue = "false") boolean unreadOnly, Pageable pageable) {
        return notificationService.list(userId, unreadOnly, pageable);
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount(@CurrentUser UUID userId) {
        return Map.of("count", notificationService.unreadCount(userId));
    }

    @PostMapping("/{id}/read")
    public void markRead(@CurrentUser UUID userId, @PathVariable UUID id) {
        notificationService.markRead(userId, id);
    }

    @PostMapping("/read-all")
    public void markAllRead(@CurrentUser UUID userId) {
        notificationService.markAllRead(userId);
    }
}
