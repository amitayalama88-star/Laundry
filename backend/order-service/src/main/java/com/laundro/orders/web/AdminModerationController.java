package com.laundro.orders.web;

import com.laundro.orders.domain.AccountStatus;
import com.laundro.orders.dto.UserResponse;
import com.laundro.orders.service.AdminModerationService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminModerationController {
    private final AdminModerationService moderationService;

    public AdminModerationController(AdminModerationService moderationService) {
        this.moderationService = moderationService;
    }

    @PostMapping("/customers/{customerId}/evict")
    public UserResponse evictCustomer(
            @PathVariable UUID customerId,
            @RequestHeader("X-Laundro-Acting-Email") String actingAdminEmail
    ) {
        return moderationService.changeUserStatus(customerId, AccountStatus.EVICTED, actingAdminEmail);
    }

    @PostMapping("/drivers/{driverId}/suspend")
    public UserResponse suspendDriver(
            @PathVariable UUID driverId,
            @RequestHeader("X-Laundro-Acting-Email") String actingAdminEmail
    ) {
        return moderationService.changeUserStatus(driverId, AccountStatus.SUSPENDED, actingAdminEmail);
    }

    @PostMapping("/users/{userId}/restore")
    public UserResponse restoreUser(
            @PathVariable UUID userId,
            @RequestHeader("X-Laundro-Acting-Email") String actingAdminEmail
    ) {
        return moderationService.changeUserStatus(userId, AccountStatus.ACTIVE, actingAdminEmail);
    }

    @PostMapping("/service-centers/{serviceCenterId}/remove")
    public Map<String, Object> removeServiceCenter(
            @PathVariable UUID serviceCenterId,
            @RequestHeader("X-Laundro-Acting-Email") String actingAdminEmail,
            @RequestBody(required = false) Map<String, String> body
    ) {
        return moderationService.removeServiceCenter(serviceCenterId, body == null ? null : body.get("reason"), actingAdminEmail);
    }
}
