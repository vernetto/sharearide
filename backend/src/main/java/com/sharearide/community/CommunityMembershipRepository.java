package com.sharearide.community;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommunityMembershipRepository extends JpaRepository<CommunityMembership, UUID> {

    Optional<CommunityMembership> findByCommunityIdAndUserId(UUID communityId, UUID userId);

    boolean existsByCommunityIdAndUserId(UUID communityId, UUID userId);

    Page<CommunityMembership> findByCommunityId(UUID communityId, Pageable pageable);

    List<CommunityMembership> findByUserId(UUID userId);

    long countByCommunityId(UUID communityId);
}
