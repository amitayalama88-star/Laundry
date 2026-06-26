package com.laundro.orders.dto;

import com.laundro.common.model.LifecycleStatus;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record StatusTransitionRequest(
        @NotNull LifecycleStatus nextStatus,
        UUID actorId,
        String source
) {
}
