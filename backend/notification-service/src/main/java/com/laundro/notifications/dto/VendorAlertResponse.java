package com.laundro.notifications.dto;

import java.time.Instant;
import java.util.UUID;

public record VendorAlertResponse(
        UUID alertId,
        UUID orderId,
        UUID servicerId,
        String vendorPhoneNumber,
        String simulatedSmsBody,
        Instant sentAt
) {
}
