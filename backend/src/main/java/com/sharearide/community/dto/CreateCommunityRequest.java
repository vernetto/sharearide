package com.sharearide.community.dto;

import com.sharearide.community.CommunityVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommunityRequest(
        @NotBlank(message = "{validation.required}") @Size(max = 255) String name,
        @Size(max = 4000) String description,
        CommunityVisibility visibility) {}
