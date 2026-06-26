package com.laundro.orders.service;

import com.laundro.orders.domain.Order;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

/**
 * Fires simulated Twilio vendor alerts when logistics milestones occur.
 */
@Component
public class NotificationClient {
    private final RestTemplate restTemplate;
    private final String notificationBaseUrl;
    private final UUID defaultServicerId;
    private final String defaultVendorPhone;

    public NotificationClient(
            RestTemplate restTemplate,
            @Value("${laundro.notifications.base-url:http://notification-service}") String notificationBaseUrl,
            @Value("${laundro.notifications.default-servicer-id:22222222-2222-4222-8222-222222222222}") UUID defaultServicerId,
            @Value("${laundro.notifications.default-vendor-phone:+15551234567}") String defaultVendorPhone
    ) {
        this.restTemplate = restTemplate;
        this.notificationBaseUrl = notificationBaseUrl;
        this.defaultServicerId = defaultServicerId;
        this.defaultVendorPhone = defaultVendorPhone;
    }

    public void notifyDriverEnRoute(Order order, int driverEtaMinutes) {
        UUID servicerId = order.getServicerId() == null ? defaultServicerId : order.getServicerId();
        restTemplate.postForEntity(
                notificationBaseUrl + "/api/notifications/vendor/driver-en-route",
                new DriverEnRouteAlertRequest(order.getId(), servicerId, defaultVendorPhone, driverEtaMinutes),
                Void.class
        );
    }

    private record DriverEnRouteAlertRequest(
            java.util.UUID orderId,
            java.util.UUID servicerId,
            String vendorPhoneNumber,
            int driverEtaMinutes
    ) {
    }
}
