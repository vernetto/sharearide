package com.sharearide.community.dto;

import com.sharearide.community.Community;
import com.sharearide.community.CommunityRole;
import com.sharearide.community.CommunityVisibility;
import java.time.Instant;
import java.util.UUID;

public record CommunityResponse(
        UUID id,
        String name,
        String slug,
        String description,
        CommunityVisibility visibility,
        String inviteCode,
        long memberCount,
        CommunityRole myRole,
        Instant createdAt) {

    public static CommunityResponse of(Community community, long memberCount, CommunityRole myRole) {
        return new CommunityResponse(
                community.getId(),
                community.getName(),
                community.getSlug(),
                community.getDescription(),
                community.getVisibility(),
                community.getInviteCode(),
                memberCount,
                myRole,
                community.getCreatedAt());
    }
}
