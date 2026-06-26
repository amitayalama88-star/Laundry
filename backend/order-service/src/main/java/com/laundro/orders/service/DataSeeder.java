package com.laundro.orders.service;

import com.laundro.common.model.RoleName;
import com.laundro.orders.domain.Role;
import com.laundro.orders.domain.User;
import com.laundro.orders.repository.RoleRepository;
import com.laundro.orders.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Component
public class DataSeeder implements CommandLineRunner {
    public static final UUID DEMO_CUSTOMER_ID = UUID.fromString("11111111-1111-4111-8111-111111111111");
    public static final UUID DEMO_SERVICER_ID = UUID.fromString("22222222-2222-4222-8222-222222222222");
    public static final UUID DEMO_ADMIN_ID = UUID.fromString("33333333-3333-4333-8333-333333333333");
    public static final UUID DEMO_DRIVER_ID = UUID.fromString("44444444-4444-4444-8444-444444444444");

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;

    public DataSeeder(RoleRepository roleRepository, UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        for (RoleName roleName : RoleName.values()) {
            roleRepository.findByName(roleName)
                    .orElseGet(() -> roleRepository.save(new Role(roleName, roleName.name().toLowerCase() + " persona")));
        }

        seedUser(DEMO_ADMIN_ID, OtpAuthService.ADMIN_EMAIL, "Laundro Root Admin", RoleName.ADMIN);
        seedUser(DEMO_CUSTOMER_ID, "customer@laundro.com", "Mina Customer", RoleName.CUSTOMER);
        seedUser(DEMO_SERVICER_ID, "servicer@laundro.com", "BrightWash Fulfillment", RoleName.SERVICER);
        seedUser(DEMO_DRIVER_ID, "driver@laundro.com", "Jordan Driver", RoleName.DRIVER);
    }

    private void seedUser(UUID id, String email, String displayName, RoleName roleName) {
        userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new IllegalStateException(roleName + " role was not seeded."));
            return userRepository.save(new User(id, email, displayName, new HashSet<>(Set.of(role))));
        });
    }
}
