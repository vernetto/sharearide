package com.sharearide.community;

import com.sharearide.common.PageResponse;
import com.sharearide.community.dto.CommunityMemberResponse;
import com.sharearide.community.dto.CommunityResponse;
import com.sharearide.community.dto.CreateCommunityRequest;
import com.sharearide.community.dto.JoinCommunityRequest;
import com.sharearide.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/communities")
public class CommunityController {

    private final CommunityService communityService;

    public CommunityController(CommunityService communityService) {
        this.communityService = communityService;
    }

    @PostMapping
    public CommunityResponse create(@CurrentUser UUID userId, @Valid @RequestBody CreateCommunityRequest request) {
        return communityService.create(userId, request);
    }

    @GetMapping("/mine")
    public List<CommunityResponse> mine(@CurrentUser UUID userId) {
        return communityService.getMine(userId);
    }

    @GetMapping("/public")
    public PageResponse<CommunityResponse> browsePublic(
            @RequestParam(required = false) String query, Pageable pageable) {
        return communityService.browsePublic(query, pageable);
    }

    @GetMapping("/{id}")
    public CommunityResponse getById(@CurrentUser UUID userId, @PathVariable UUID id) {
        return communityService.getById(userId, id);
    }

    @PostMapping("/join")
    public CommunityResponse joinByInviteCode(
            @CurrentUser UUID userId, @Valid @RequestBody JoinCommunityRequest request) {
        return communityService.joinByInviteCode(userId, request.inviteCode());
    }

    @PostMapping("/{id}/join")
    public CommunityResponse joinPublic(@CurrentUser UUID userId, @PathVariable UUID id) {
        return communityService.joinPublic(userId, id);
    }

    @DeleteMapping("/{id}/members/me")
    public void leave(@CurrentUser UUID userId, @PathVariable UUID id) {
        communityService.leave(userId, id);
    }

    @GetMapping("/{id}/members")
    public PageResponse<CommunityMemberResponse> members(
            @CurrentUser UUID userId, @PathVariable UUID id, Pageable pageable) {
        return communityService.listMembers(userId, id, pageable);
    }

    @PostMapping("/{id}/invite-code/regenerate")
    public CommunityResponse regenerateInviteCode(@CurrentUser UUID userId, @PathVariable UUID id) {
        return communityService.regenerateInviteCode(userId, id);
    }
}
