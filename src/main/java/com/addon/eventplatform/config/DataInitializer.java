package com.addon.eventplatform.config;

import com.addon.eventplatform.entity.Role;
import com.addon.eventplatform.entity.User;
import com.addon.eventplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Seeds the platform admin (and an optional demo organization) on first start. */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}") private String adminEmail;
    @Value("${app.admin.password}") private String adminPassword;
    @Value("${app.seed-demo}") private boolean seedDemo;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmailIgnoreCase(adminEmail)) {
            User admin = new User();
            admin.setOrganizationName("Platform Admin");
            admin.setEmail(adminEmail.toLowerCase());
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            log.info("Admin account created: {}", adminEmail);
        }
        if (seedDemo && !userRepository.existsByEmailIgnoreCase("demo@org.com")) {
            User demo = new User();
            demo.setOrganizationName("Demo Organization");
            demo.setEmail("demo@org.com");
            demo.setPhone("9999999999");
            demo.setDescription("Demo account for reviewers.");
            demo.setPassword(passwordEncoder.encode("Demo@12345"));
            userRepository.save(demo);
            log.info("Demo organization created: demo@org.com");
        }
    }
}
