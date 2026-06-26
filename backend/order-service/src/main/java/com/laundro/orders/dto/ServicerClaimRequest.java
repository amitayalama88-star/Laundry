package com.laundro.orders.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ServicerClaimRequest(
        @NotNull UUID servicerId,
        @NotBlank String source
) {
}
