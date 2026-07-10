package com.sharearide.community.dto;

import jakarta.validation.constraints.NotBlank;

public record JoinCommunityRequest(@NotBlank(message = "{validation.required}") String inviteCode) {}
