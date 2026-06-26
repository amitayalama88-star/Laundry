package com.laundro.orders.service;

import com.laundro.common.events.AuditEvent;
import com.laundro.common.model.RoleName;
import com.laundro.orders.domain.AccountStatus;
import com.laundro.orders.domain.User;
import com.laundro.orders.dto.UserResponse;
import com.laundro.orders.repository.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class AdminModerationService {
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public AdminModerationService(UserRepository userRepository, SimpMessagingTemplate messagingTemplate) {
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public UserResponse changeUserStatus(UUID userId, AccountStatus status, String actingAdminEmail) {
        requireRootAdmin(actingAdminEmail);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        user.setAccountStatus(status);
        publishAudit("USER_" + status, "User %s marked %s.".formatted(user.getEmail(), status), Map.of("userId", userId));
        return UserResponse.from(user);
    }

    public Map<String, Object> removeServiceCenter(UUID serviceCenterId, String reason, String actingAdminEmail) {
        requireRootAdmin(actingAdminEmail);
        publishAudit(
                "SERVICE_CENTER_REMOVED",
                "Service center removed from active lookup.",
                Map.of("serviceCenterId", serviceCenterId, "reason", reason == null ? "Removed by admin." : reason)
        );
        return Map.of(
                "serviceCenterId", serviceCenterId,
                "active", false,
                "reason", reason == null ? "Removed by admin moderation command." : reason
        );
    }

    private void requireRootAdmin(String actingAdminEmail) {
        if (actingAdminEmail == null || !OtpAuthService.ADMIN_EMAIL.equalsIgnoreCase(actingAdminEmail.trim())) {
            throw new IllegalStateException("Admin moderation requires admin@laundro.com.");
        }

        User admin = userRepository.findByEmailIgnoreCase(OtpAuthService.ADMIN_EMAIL)
                .orElseThrow(() -> new IllegalStateException("Root admin account has not been seeded."));
        if (admin.getRoles().stream().noneMatch(role -> role.getName() == RoleName.ADMIN)) {
            throw new IllegalStateException("Root admin account is missing the ADMIN role.");
        }
    }

    private void publishAudit(String eventType, String message, Map<String, Object> metadata) {
        messagingTemplate.convertAndSend("/topic/admin/events", AuditEvent.now("order-service", eventType, message, metadata));
    }
}
