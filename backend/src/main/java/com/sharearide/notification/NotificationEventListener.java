package com.sharearide.notification;

import com.sharearide.email.EmailSender;
import com.sharearide.email.EmailTemplateService;
import com.sharearide.event.NotificationTriggerEvent;
import com.sharearide.user.User;
import com.sharearide.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Single consumer for every {@link NotificationTriggerEvent} published across the app. Runs
 * {@code AFTER_COMMIT} so it never observes a not-yet-durable row, and {@code @Async} so the
 * triggering request isn't blocked on notification persistence or email delivery.
 *
 * <p>Known gap (accepted at MVP scale): there's no outbox/durability layer, so a process crash
 * between the originating transaction's commit and this listener completing would silently drop
 * that one notification. In-app persistence and email delivery are isolated from each other below
 * so a failure in one never prevents the other.
 */
@Component
public class NotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);

    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final EmailSender emailSender;
    private final EmailTemplateService emailTemplateService;

    public NotificationEventListener(
            NotificationService notificationService,
            UserRepository userRepository,
            EmailSender emailSender,
            EmailTemplateService emailTemplateService) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
        this.emailSender = emailSender;
        this.emailTemplateService = emailTemplateService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onNotificationTrigger(NotificationTriggerEvent event) {
        try {
            notificationService.create(
                    event.recipientUserId(), event.type(), event.referenceType(), event.referenceId(), event.payload());
        } catch (Exception e) {
            log.error("Failed to persist in-app notification for user {}", event.recipientUserId(), e);
        }

        try {
            User recipient = userRepository.findById(event.recipientUserId()).orElse(null);
            if (recipient == null) {
                return;
            }
            var rendered = emailTemplateService.render(
                    event.type(),
                    recipient.getPreferredLocale(),
                    recipient.getDisplayName(),
                    event.referenceType(),
                    event.referenceId(),
                    event.payload());
            emailSender.send(recipient.getEmail(), rendered.subject(), rendered.body());
        } catch (Exception e) {
            log.warn("Failed to send notification email for user {}", event.recipientUserId(), e);
        }
    }
}
