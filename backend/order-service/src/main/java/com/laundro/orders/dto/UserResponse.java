package com.laundro.orders.dto;

import com.laundro.common.model.RoleName;
import com.laundro.orders.domain.AccountStatus;
import com.laundro.orders.domain.User;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record UserResponse(
        UUID id,
        String email,
        String displayName,
        AccountStatus accountStatus,
        Set<RoleName> roles
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getAccountStatus(),
                user.getRoles().stream().map(role -> role.getName()).collect(Collectors.toUnmodifiableSet())
        );
    }
}
