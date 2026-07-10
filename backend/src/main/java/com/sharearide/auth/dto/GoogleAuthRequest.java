package com.sharearide.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record GoogleAuthRequest(
        @NotBlank(message = "{validation.required}") String idToken,
        /** The frontend's current i18next language, e.g. "en" - used only to seed a brand-new user's preferred locale. */
        String locale) {}
