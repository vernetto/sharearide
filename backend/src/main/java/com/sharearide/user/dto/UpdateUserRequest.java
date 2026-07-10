package com.sharearide.user.dto;

import com.sharearide.common.SupportedLocale;

public record UpdateUserRequest(String displayName, SupportedLocale preferredLocale) {}
