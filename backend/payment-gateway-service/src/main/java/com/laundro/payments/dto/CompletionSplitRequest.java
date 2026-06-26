package com.laundro.payments.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CompletionSplitRequest(
        @NotNull UUID driverId,
        @NotNull UUID servicerId,
        @Min(1) int amountCents
) {
}
