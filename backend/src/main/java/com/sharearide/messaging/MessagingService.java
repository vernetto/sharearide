package com.sharearide.messaging;

import com.sharearide.common.PageResponse;
import com.sharearide.common.exception.ForbiddenException;
import com.sharearide.common.exception.NotFoundException;
import com.sharearide.event.NotificationTriggerEvent;
import com.sharearide.messaging.dto.MessageResponse;
import com.sharearide.messaging.dto.MessageThreadResponse;
import com.sharearide.notification.NotificationReferenceType;
import com.sharearide.notification.NotificationType;
import com.sharearide.ride.RideOffer;
import com.sharearide.user.User;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessagingService {

    private static final int PREVIEW_LENGTH = 140;

    private final MessageThreadRepository threadRepository;
    private final ThreadParticipantRepository participantRepository;
    private final MessageRepository messageRepository;
    private final ApplicationEventPublisher eventPublisher;

    public MessagingService(
            MessageThreadRepository threadRepository,
            ThreadParticipantRepository participantRepository,
            MessageRepository messageRepository,
            ApplicationEventPublisher eventPublisher) {
        this.threadRepository = threadRepository;
        this.participantRepository = participantRepository;
        this.messageRepository = messageRepository;
        this.eventPublisher = eventPublisher;
    }

    /** Used by {@code BookingRequestService} to attach a chat thread to a booking request. */
    @Transactional
    public MessageThread getOrCreateThread(RideOffer rideOffer, User initiator) {
        return threadRepository
                .findByRideOfferIdAndInitiatorId(rideOffer.getId(), initiator.getId())
                .orElseGet(() -> {
                    MessageThread thread = new MessageThread();
                    thread.setRideOffer(rideOffer);
                    thread.setInitiator(initiator);
                    thread.setDriver(rideOffer.getDriver());
                    thread = threadRepository.save(thread);
                    addParticipant(thread, initiator);
                    addParticipant(thread, rideOffer.getDriver());
                    return thread;
                });
    }

    /** Used by {@code BookingRequestService} to record request/accept/decline/cancel events in the thread. */
    @Transactional
    public void postSystemMessage(MessageThread thread, String body) {
        Message message = new Message();
        message.setThread(thread);
        message.setSystem(true);
        message.setBody(body);
        messageRepository.save(message);
        thread.setLastMessageAt(Instant.now());
        threadRepository.save(thread);
    }

    @Transactional
    public MessageResponse sendMessage(UUID userId, UUID threadId, String body) {
        MessageThread thread = requireThread(threadId);
        ThreadParticipant participant = requireParticipant(threadId, userId);
        User sender = participant.getUser();

        Message message = new Message();
        message.setThread(thread);
        message.setSender(sender);
        message.setBody(body);
        message = messageRepository.save(message);

        thread.setLastMessageAt(Instant.now());
        threadRepository.save(thread);

        boolean senderIsInitiator = thread.getInitiator().getId().equals(userId);
        User recipient = senderIsInitiator ? thread.getDriver() : thread.getInitiator();
        eventPublisher.publishEvent(new NotificationTriggerEvent(
                recipient.getId(),
                NotificationType.NEW_MESSAGE,
                NotificationReferenceType.THREAD,
                threadId,
                Map.of("senderName", sender.getDisplayName(), "preview", preview(body))));

        return MessageResponse.from(message);
    }

    @Transactional(readOnly = true)
    public PageResponse<MessageThreadResponse> listMine(UUID userId, Pageable pageable) {
        return PageResponse.of(
                threadRepository.findByInitiatorIdOrDriverIdOrderByLastMessageAtDesc(userId, userId, pageable),
                thread -> MessageThreadResponse.of(thread, userId, unreadCount(thread.getId(), userId)));
    }

    @Transactional(readOnly = true)
    public MessageThreadResponse getThread(UUID userId, UUID threadId) {
        MessageThread thread = requireThread(threadId);
        requireParticipant(threadId, userId);
        return MessageThreadResponse.of(thread, userId, unreadCount(threadId, userId));
    }

    @Transactional(readOnly = true)
    public PageResponse<MessageResponse> listMessages(UUID userId, UUID threadId, Pageable pageable) {
        requireParticipant(threadId, userId);
        return PageResponse.of(
                messageRepository.findByThreadIdOrderByCreatedAtAsc(threadId, pageable), MessageResponse::from);
    }

    @Transactional
    public void markRead(UUID userId, UUID threadId) {
        ThreadParticipant participant = requireParticipant(threadId, userId);
        participant.setLastReadAt(Instant.now());
        participantRepository.save(participant);
    }

    private long unreadCount(UUID threadId, UUID userId) {
        Instant lastReadAt = participantRepository
                .findByThreadIdAndUserId(threadId, userId)
                .map(ThreadParticipant::getLastReadAt)
                .orElse(null);
        return lastReadAt == null
                ? messageRepository.countUnread(threadId, userId)
                : messageRepository.countUnreadSince(threadId, userId, lastReadAt);
    }

    private void addParticipant(MessageThread thread, User user) {
        ThreadParticipant participant = new ThreadParticipant();
        participant.setThread(thread);
        participant.setUser(user);
        participantRepository.save(participant);
    }

    private MessageThread requireThread(UUID threadId) {
        return threadRepository.findById(threadId).orElseThrow(() -> new NotFoundException("Conversation not found"));
    }

    private ThreadParticipant requireParticipant(UUID threadId, UUID userId) {
        return participantRepository
                .findByThreadIdAndUserId(threadId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not part of this conversation"));
    }

    private String preview(String body) {
        return body.length() > PREVIEW_LENGTH ? body.substring(0, PREVIEW_LENGTH) + "..." : body;
    }
}
