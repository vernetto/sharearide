package com.sharearide.messaging.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(@NotBlank(message = "{validation.required}") @Size(max = 4000) String body) {}
