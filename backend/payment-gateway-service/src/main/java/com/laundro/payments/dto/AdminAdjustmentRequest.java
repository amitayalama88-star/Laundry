package com.laundro.payments.dto;

import com.laundro.payments.domain.TransactionType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AdminAdjustmentRequest(
        UUID orderId,
        @NotNull UUID customerId,
        @NotNull TransactionType type,
        @Min(1) int amountCents,
        @NotBlank String memo
) {
}
