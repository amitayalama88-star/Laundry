package com.laundro.notifications.service;

import com.laundro.notifications.dto.DriverEnRouteAlertRequest;
import com.laundro.notifications.dto.InboundSmsRequest;
import com.laundro.notifications.dto.VendorAlertResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VendorAlertService {
    private final Map<UUID, VendorAlertResponse> alertsByOrder = new ConcurrentHashMap<>();
    private final RestTemplate restTemplate;
    private final String orderBaseUrl;

    public VendorAlertService(
            RestTemplate restTemplate,
            @Value("${laundro.orders.base-url:http://order-service}") String orderBaseUrl
    ) {
        this.restTemplate = restTemplate;
        this.orderBaseUrl = orderBaseUrl;
    }

    public VendorAlertResponse driverEnRoute(DriverEnRouteAlertRequest request) {
        String body = "Laundro order %s is en route. Reply YES to claim processing. ETA: %d min."
                .formatted(request.orderId(), request.driverEtaMinutes());
        VendorAlertResponse response = new VendorAlertResponse(
                UUID.randomUUID(),
                request.orderId(),
                request.servicerId(),
                request.vendorPhoneNumber(),
                body,
                Instant.now()
        );
        alertsByOrder.put(request.orderId(), response);
        return response;
    }

    public Map<String, Object> inboundSms(InboundSmsRequest request) {
        if (!"YES".equals(request.body().trim().toUpperCase(Locale.ROOT))) {
            return Map.of("accepted", false, "message", "Only YES auto-claims a Laundro processing job.");
        }

        restTemplate.postForObject(
                orderBaseUrl + "/api/orders/{orderId}/servicer-claim",
                Map.of("servicerId", request.servicerId(), "source", "twilio-sms-webhook"),
                Object.class,
                request.orderId()
        );

        return Map.of(
                "accepted", true,
                "orderId", request.orderId(),
                "servicerId", request.servicerId(),
                "message", "Vendor accepted by SMS reply."
        );
    }
}
