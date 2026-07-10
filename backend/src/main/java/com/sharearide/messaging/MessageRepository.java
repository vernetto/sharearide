package com.sharearide.messaging;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    Page<Message> findByThreadIdOrderByCreatedAtAsc(UUID threadId, Pageable pageable);

    List<Message> findByThreadIdAndCreatedAtAfterOrderByCreatedAtAsc(UUID threadId, Instant after);

    // "sender <> :userId" would silently exclude system messages (sender IS NULL) under SQL's
    // three-valued logic, so those are explicitly included via the "sender IS NULL" clause.
    @Query("SELECT COUNT(m) FROM Message m WHERE m.thread.id = :threadId AND (m.sender IS NULL OR m.sender.id <> :userId) "
            + "AND m.createdAt > :after")
    long countUnreadSince(@Param("threadId") UUID threadId, @Param("userId") UUID userId, @Param("after") Instant after);

    @Query("SELECT COUNT(m) FROM Message m WHERE m.thread.id = :threadId AND (m.sender IS NULL OR m.sender.id <> :userId)")
    long countUnread(@Param("threadId") UUID threadId, @Param("userId") UUID userId);
}
