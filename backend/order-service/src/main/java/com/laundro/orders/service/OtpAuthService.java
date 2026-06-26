package com.laundro.orders.service;

import com.laundro.common.model.RoleName;
import com.laundro.orders.domain.Role;
import com.laundro.orders.domain.User;
import com.laundro.orders.dto.UserResponse;
import com.laundro.orders.repository.RoleRepository;
import com.laundro.orders.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Passwordless auth scaffold.
 *
 * OTPs are intentionally in memory for local development. Production should
 * persist hashed challenges, rate-limit requests, and send through email.
 */
@Service
public class OtpAuthService {
    public static final String ADMIN_EMAIL = "admin@laundro.com";

    private final SecureRandom random = new SecureRandom();
    private final Map<String, OtpChallenge> challenges = new HashMap<>();
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final Clock clock;

    public OtpAuthService(UserRepository userRepository, RoleRepository roleRepository, Clock clock) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.clock = clock;
    }

    public String issueChallenge(String email, String displayName) {
        String normalizedEmail = normalize(email);
        if (normalizedEmail.equals(ADMIN_EMAIL)) {
            userRepository.findByEmailIgnoreCase(ADMIN_EMAIL)
                    .orElseThrow(() -> new IllegalStateException("Root admin account has not been seeded."));
        }

        String code = "%06d".formatted(random.nextInt(1_000_000));
        challenges.put(normalizedEmail, new OtpChallenge(code, displayName, Instant.now(clock).plus(10, ChronoUnit.MINUTES)));
        return code;
    }

    @Transactional
    public UserResponse verify(String email, String code) {
        String normalizedEmail = normalize(email);
        OtpChallenge challenge = challenges.get(normalizedEmail);
        if (challenge == null || challenge.expiresAt().isBefore(Instant.now(clock)) || !challenge.code().equals(code)) {
            throw new IllegalArgumentException("Invalid or expired OTP code.");
        }

        challenges.remove(normalizedEmail);
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseGet(() -> userRepository.save(new User(normalizedEmail, challenge.displayName(), defaultRolesFor(normalizedEmail))));

        if (normalizedEmail.equals(ADMIN_EMAIL) && user.getRoles().stream().noneMatch(role -> role.getName() == RoleName.ADMIN)) {
            throw new IllegalStateException("Admin portal is restricted to the seeded root account.");
        }

        return UserResponse.from(user);
    }

    private Set<Role> defaultRolesFor(String email) {
        if (email.equals(ADMIN_EMAIL)) {
            throw new IllegalArgumentException("Admin access requires the seeded admin@laundro.com account.");
        }

        RoleName roleName = switch (email) {
            case "driver@laundro.com" -> RoleName.DRIVER;
            case "servicer@laundro.com" -> RoleName.SERVICER;
            default -> RoleName.CUSTOMER;
        };

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException(roleName + " role has not been seeded."));
        return Set.of(role);
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private record OtpChallenge(String code, String displayName, Instant expiresAt) {
    }
}
