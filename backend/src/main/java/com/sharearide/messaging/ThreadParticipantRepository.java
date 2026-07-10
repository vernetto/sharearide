package com.sharearide.messaging;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ThreadParticipantRepository extends JpaRepository<ThreadParticipant, UUID> {

    List<ThreadParticipant> findByThreadId(UUID threadId);

    Optional<ThreadParticipant> findByThreadIdAndUserId(UUID threadId, UUID userId);

    List<ThreadParticipant> findByUserId(UUID userId);
}
