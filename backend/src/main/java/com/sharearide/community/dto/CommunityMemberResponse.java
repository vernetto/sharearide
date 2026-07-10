package com.sharearide.community.dto;

import com.sharearide.community.CommunityMembership;
import com.sharearide.community.CommunityRole;
import java.time.Instant;
import java.util.UUID;

public record CommunityMemberResponse(
        UUID userId, String displayName, String avatarUrl, CommunityRole role, Instant joinedAt) {

    public static CommunityMemberResponse from(CommunityMembership membership) {
        return new CommunityMemberResponse(
                membership.getUser().getId(),
                membership.getUser().getDisplayName(),
                membership.getUser().getAvatarUrl(),
                membership.getRole(),
                membership.getJoinedAt());
    }
}
