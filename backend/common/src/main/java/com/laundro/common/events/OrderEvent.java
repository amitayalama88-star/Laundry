package com.laundro.common.events;

import com.laundro.common.model.LifecycleStatus;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record OrderEvent(
        UUID eventId,
        UUID orderId,
        LifecycleStatus status,
        UUID customerId,
        UUID driverId,
        UUID servicerId,
        String message,
        Instant occurredAt,
        Map<String, Object> metadata
) {
    public static OrderEvent now(
            UUID orderId,
            LifecycleStatus status,
            UUID customerId,
            UUID driverId,
            UUID servicerId,
            String message,
            Map<String, Object> metadata
    ) {
        return new OrderEvent(
                UUID.randomUUID(),
                orderId,
                status,
                customerId,
                driverId,
                servicerId,
                message,
                Instant.now(),
                metadata == null ? Map.of() : Map.copyOf(metadata)
        );
    }
}
