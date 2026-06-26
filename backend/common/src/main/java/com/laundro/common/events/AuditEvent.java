package com.laundro.common.events;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record AuditEvent(
        UUID eventId,
        String sourceService,
        String eventType,
        String message,
        Instant occurredAt,
        Map<String, Object> metadata
) {
    public static AuditEvent now(String sourceService, String eventType, String message, Map<String, Object> metadata) {
        return new AuditEvent(UUID.randomUUID(), sourceService, eventType, message, Instant.now(), metadata);
    }
}
