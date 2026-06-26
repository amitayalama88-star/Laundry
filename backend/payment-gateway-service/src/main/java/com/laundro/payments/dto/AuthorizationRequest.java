package com.laundro.payments.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AuthorizationRequest(
        @NotNull UUID customerId,
        @Min(1) int amountCents
) {
}
