package com.auth.config;

import com.auth.entity.Role;
import com.auth.entity.User;
import com.auth.repository.RoleRepository;
import com.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initData(RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            // Create roles if they don't exist
            if (!roleRepository.existsByName(Role.RoleName.ROLE_USER)) {
                roleRepository.save(Role.builder().name(Role.RoleName.ROLE_USER).build());
                logger.info("Created ROLE_USER");
            }

            if (!roleRepository.existsByName(Role.RoleName.ROLE_ADMIN)) {
                roleRepository.save(Role.builder().name(Role.RoleName.ROLE_ADMIN).build());
                logger.info("Created ROLE_ADMIN");
            }

            // Create default admin user if it doesn't exist
            if (!userRepository.existsByEmail("admin@example.com")) {
                Role adminRole = roleRepository.findByName(Role.RoleName.ROLE_ADMIN)
                        .orElseThrow(() -> new RuntimeException("Admin role not found"));
                Role userRole = roleRepository.findByName(Role.RoleName.ROLE_USER)
                        .orElseThrow(() -> new RuntimeException("User role not found"));

                User admin = User.builder()
                        .email("admin@example.com")
                        .password(passwordEncoder.encode("Admin@123"))
                        .firstName("Admin")
                        .lastName("User")
                        .enabled(true)
                        .accountNonLocked(true)
                        .twoFactorEnabled(false)
                        .build();

                admin.addRole(adminRole);
                admin.addRole(userRole);

                userRepository.save(admin);
                logger.info("Created default admin user: admin@example.com / Admin@123");
                logger.warn("⚠️  Please change the default admin password in production!");
            }
        };
    }
}
