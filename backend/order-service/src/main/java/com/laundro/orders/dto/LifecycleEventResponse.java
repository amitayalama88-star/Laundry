package com.laundro.orders.dto;

import com.laundro.common.model.LifecycleStatus;
import com.laundro.orders.domain.OrderLifecycleEvent;

import java.time.Instant;
import java.util.UUID;

public record LifecycleEventResponse(
        UUID id,
        UUID orderId,
        LifecycleStatus status,
        String message,
        String source,
        Instant occurredAt
) {
    public static LifecycleEventResponse from(OrderLifecycleEvent event) {
        return new LifecycleEventResponse(
                event.getId(),
                event.getOrder().getId(),
                event.getStatus(),
                event.getMessage(),
                event.getSource(),
                event.getOccurredAt()
        );
    }
}
