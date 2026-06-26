package com.laundro.notifications.web;

import com.laundro.notifications.dto.DriverEnRouteAlertRequest;
import com.laundro.notifications.dto.InboundSmsRequest;
import com.laundro.notifications.dto.VendorAlertResponse;
import com.laundro.notifications.service.VendorAlertService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class NotificationController {
    private final VendorAlertService vendorAlertService;

    public NotificationController(VendorAlertService vendorAlertService) {
        this.vendorAlertService = vendorAlertService;
    }

    @PostMapping("/alerts/driver-en-route")
    public VendorAlertResponse driverEnRoute(@Valid @RequestBody DriverEnRouteAlertRequest request) {
        return vendorAlertService.driverEnRoute(request);
    }

    @PostMapping("/webhooks/twilio/inbound")
    public Map<String, Object> inboundSms(@Valid @RequestBody InboundSmsRequest request) {
        return vendorAlertService.inboundSms(request);
    }
}
