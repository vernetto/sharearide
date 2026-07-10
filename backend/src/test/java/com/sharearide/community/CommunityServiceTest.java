package com.sharearide.community;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sharearide.AbstractIntegrationTest;
import com.sharearide.common.exception.ConflictException;
import com.sharearide.common.exception.ForbiddenException;
import com.sharearide.community.dto.CommunityResponse;
import com.sharearide.community.dto.CreateCommunityRequest;
import com.sharearide.user.User;
import com.sharearide.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

class CommunityServiceTest extends AbstractIntegrationTest {

    @Autowired
    private CommunityService communityService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void ownerCreatesACommunityAndAnotherUserJoinsByInviteCode() {
        User owner = userRepository.save(newUser("owner-sub", "owner@example.com"));
        User rider = userRepository.save(newUser("rider-sub", "rider@example.com"));

        CommunityResponse created = communityService.create(
                owner.getId(), new CreateCommunityRequest("Aosta Runners", "A ride-sharing club", CommunityVisibility.PRIVATE));
        assertThat(created.myRole()).isEqualTo(CommunityRole.OWNER);
        assertThat(created.memberCount()).isEqualTo(1);
        assertThat(created.slug()).isEqualTo("aosta-runners");

        CommunityResponse joined = communityService.joinByInviteCode(rider.getId(), created.inviteCode());
        assertThat(joined.myRole()).isEqualTo(CommunityRole.MEMBER);
        assertThat(joined.memberCount()).isEqualTo(2);

        assertThatThrownBy(() -> communityService.joinByInviteCode(rider.getId(), created.inviteCode()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void privateCommunityIsNotVisibleToNonMembers() {
        User owner = userRepository.save(newUser("owner-2", "owner2@example.com"));
        User outsider = userRepository.save(newUser("outsider", "outsider@example.com"));

        CommunityResponse created = communityService.create(
                owner.getId(), new CreateCommunityRequest("Private Club", null, CommunityVisibility.PRIVATE));

        assertThatThrownBy(() -> communityService.getById(outsider.getId(), created.id()))
                .isInstanceOf(ForbiddenException.class);
        assertThat(communityService.getById(owner.getId(), created.id()).id()).isEqualTo(created.id());
    }

    @Test
    void publicCommunityCanBeJoinedDirectlyAndAppearsInBrowseResults() {
        User owner = userRepository.save(newUser("owner-3", "owner3@example.com"));
        User joiner = userRepository.save(newUser("joiner", "joiner@example.com"));

        CommunityResponse created = communityService.create(
                owner.getId(), new CreateCommunityRequest("Open Aosta Valley Club", null, CommunityVisibility.PUBLIC));

        CommunityResponse joined = communityService.joinPublic(joiner.getId(), created.id());
        assertThat(joined.myRole()).isEqualTo(CommunityRole.MEMBER);

        var page = communityService.browsePublic("Open Aosta", PageRequest.of(0, 10));
        assertThat(page.content()).extracting(CommunityResponse::id).contains(created.id());
    }

    @Test
    void ownerCannotLeaveAPopulatedCommunityWithoutTransferringOwnership() {
        User owner = userRepository.save(newUser("owner-4", "owner4@example.com"));
        User member = userRepository.save(newUser("member-4", "member4@example.com"));

        CommunityResponse created = communityService.create(
                owner.getId(), new CreateCommunityRequest("Guarded Club", null, CommunityVisibility.PRIVATE));
        communityService.joinByInviteCode(member.getId(), created.inviteCode());

        assertThatThrownBy(() -> communityService.leave(owner.getId(), created.id()))
                .isInstanceOf(ConflictException.class);

        // The sole owner of an otherwise-empty community may still leave.
        communityService.leave(member.getId(), created.id());
        communityService.leave(owner.getId(), created.id());
    }

    private User newUser(String googleSub, String email) {
        User user = new User();
        user.setGoogleSub(googleSub);
        user.setEmail(email);
        user.setDisplayName(email);
        return user;
    }
}
