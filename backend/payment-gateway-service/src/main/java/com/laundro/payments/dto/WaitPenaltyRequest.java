package com.laundro.payments.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record WaitPenaltyRequest(
        @NotNull UUID customerId,
        @NotNull UUID driverId,
        @Min(1) int amountCents
) {
}
