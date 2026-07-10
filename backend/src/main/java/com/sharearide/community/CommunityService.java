package com.sharearide.community;

import com.sharearide.common.PageResponse;
import com.sharearide.common.exception.ConflictException;
import com.sharearide.common.exception.ForbiddenException;
import com.sharearide.common.exception.NotFoundException;
import com.sharearide.community.dto.CommunityMemberResponse;
import com.sharearide.community.dto.CommunityResponse;
import com.sharearide.community.dto.CreateCommunityRequest;
import com.sharearide.user.User;
import com.sharearide.user.UserRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommunityService {

    private static final String INVITE_CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CommunityRepository communityRepository;
    private final CommunityMembershipRepository membershipRepository;
    private final UserRepository userRepository;

    public CommunityService(
            CommunityRepository communityRepository,
            CommunityMembershipRepository membershipRepository,
            UserRepository userRepository) {
        this.communityRepository = communityRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CommunityResponse create(UUID userId, CreateCommunityRequest request) {
        User user = userRepository.getReferenceById(userId);

        Community community = new Community();
        community.setName(request.name());
        community.setDescription(request.description());
        community.setVisibility(request.visibility() != null ? request.visibility() : CommunityVisibility.PRIVATE);
        community.setSlug(generateUniqueSlug(request.name()));
        community.setInviteCode(generateUniqueInviteCode());
        community.setCreatedBy(user);
        community = communityRepository.save(community);

        CommunityMembership membership = new CommunityMembership();
        membership.setCommunity(community);
        membership.setUser(user);
        membership.setRole(CommunityRole.OWNER);
        membership.setJoinedAt(Instant.now());
        membershipRepository.save(membership);

        return CommunityResponse.of(community, 1, CommunityRole.OWNER);
    }

    @Transactional(readOnly = true)
    public List<CommunityResponse> getMine(UUID userId) {
        return membershipRepository.findByUserId(userId).stream()
                .map(m -> CommunityResponse.of(
                        m.getCommunity(), membershipRepository.countByCommunityId(m.getCommunity().getId()), m.getRole()))
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<CommunityResponse> browsePublic(String query, Pageable pageable) {
        Page<Community> page = communityRepository.findByVisibilityAndNameContainingIgnoreCase(
                CommunityVisibility.PUBLIC, query == null ? "" : query, pageable);
        return PageResponse.of(
                page,
                community -> CommunityResponse.of(
                        community, membershipRepository.countByCommunityId(community.getId()), null));
    }

    @Transactional(readOnly = true)
    public CommunityResponse getById(UUID userId, UUID communityId) {
        Community community = requireCommunity(communityId);
        CommunityRole myRole = membershipRepository
                .findByCommunityIdAndUserId(communityId, userId)
                .map(CommunityMembership::getRole)
                .orElse(null);
        if (community.getVisibility() == CommunityVisibility.PRIVATE && myRole == null) {
            throw new ForbiddenException("You must be a member to view this community");
        }
        return CommunityResponse.of(community, membershipRepository.countByCommunityId(communityId), myRole);
    }

    @Transactional
    public CommunityResponse joinByInviteCode(UUID userId, String inviteCode) {
        Community community = communityRepository
                .findByInviteCode(inviteCode)
                .orElseThrow(() -> new NotFoundException("Invalid invite code"));
        return join(userId, community);
    }

    @Transactional
    public CommunityResponse joinPublic(UUID userId, UUID communityId) {
        Community community = requireCommunity(communityId);
        if (community.getVisibility() != CommunityVisibility.PUBLIC) {
            throw new ForbiddenException("This community requires an invite code to join");
        }
        return join(userId, community);
    }

    private CommunityResponse join(UUID userId, Community community) {
        if (membershipRepository.existsByCommunityIdAndUserId(community.getId(), userId)) {
            throw new ConflictException("You are already a member of this community");
        }
        User user = userRepository.getReferenceById(userId);
        CommunityMembership membership = new CommunityMembership();
        membership.setCommunity(community);
        membership.setUser(user);
        membership.setRole(CommunityRole.MEMBER);
        membership.setJoinedAt(Instant.now());
        membershipRepository.save(membership);
        return CommunityResponse.of(
                community, membershipRepository.countByCommunityId(community.getId()), CommunityRole.MEMBER);
    }

    @Transactional
    public void leave(UUID userId, UUID communityId) {
        CommunityMembership membership = requireMembership(communityId, userId);
        if (membership.getRole() == CommunityRole.OWNER
                && membershipRepository.countByCommunityId(communityId) > 1) {
            throw new ConflictException("Transfer ownership before leaving a community with other members");
        }
        membershipRepository.delete(membership);
    }

    @Transactional(readOnly = true)
    public PageResponse<CommunityMemberResponse> listMembers(UUID userId, UUID communityId, Pageable pageable) {
        requireMembership(communityId, userId);
        return PageResponse.of(membershipRepository.findByCommunityId(communityId, pageable), CommunityMemberResponse::from);
    }

    @Transactional
    public CommunityResponse regenerateInviteCode(UUID userId, UUID communityId) {
        CommunityMembership membership = requireMembership(communityId, userId);
        if (membership.getRole() != CommunityRole.OWNER && membership.getRole() != CommunityRole.ADMIN) {
            throw new ForbiddenException("Only owners or admins can regenerate the invite code");
        }
        Community community = membership.getCommunity();
        community.setInviteCode(generateUniqueInviteCode());
        community = communityRepository.save(community);
        return CommunityResponse.of(community, membershipRepository.countByCommunityId(communityId), membership.getRole());
    }

    private Community requireCommunity(UUID communityId) {
        return communityRepository.findById(communityId).orElseThrow(() -> new NotFoundException("Community not found"));
    }

    private CommunityMembership requireMembership(UUID communityId, UUID userId) {
        return membershipRepository
                .findByCommunityIdAndUserId(communityId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this community"));
    }

    private String generateUniqueSlug(String name) {
        String base = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-+|-+$)", "");
        if (base.isBlank()) {
            base = "community";
        }
        String slug = base;
        int suffix = 1;
        while (communityRepository.existsBySlug(slug)) {
            suffix++;
            slug = base + "-" + suffix;
        }
        return slug;
    }

    private String generateUniqueInviteCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(8);
            for (int i = 0; i < 8; i++) {
                sb.append(INVITE_CODE_ALPHABET.charAt(RANDOM.nextInt(INVITE_CODE_ALPHABET.length())));
            }
            code = sb.toString();
        } while (communityRepository.existsByInviteCode(code));
        return code;
    }
}
