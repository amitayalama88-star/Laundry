package com.laundro.notifications.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record InboundSmsRequest(
        @NotBlank String from,
        @NotBlank String body,
        @NotNull UUID orderId,
        @NotNull UUID servicerId
) {
}
