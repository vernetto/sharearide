package com.sharearide.user.dto;

import com.sharearide.common.SupportedLocale;
import com.sharearide.user.User;
import java.util.UUID;

public record UserResponse(
        UUID id, String email, String displayName, String avatarUrl, SupportedLocale preferredLocale) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(), user.getEmail(), user.getDisplayName(), user.getAvatarUrl(), user.getPreferredLocale());
    }
}
