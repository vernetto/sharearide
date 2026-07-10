package com.sharearide.community;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommunityRepository extends JpaRepository<Community, UUID> {

    Optional<Community> findByInviteCode(String inviteCode);

    Optional<Community> findBySlug(String slug);

    boolean existsBySlug(String slug);

    boolean existsByInviteCode(String inviteCode);

    Page<Community> findByVisibilityAndNameContainingIgnoreCase(
            CommunityVisibility visibility, String query, Pageable pageable);
}
