package com.sharearide.auth.dto;

import com.sharearide.user.dto.UserResponse;

public record AuthResponse(String token, UserResponse user) {}
