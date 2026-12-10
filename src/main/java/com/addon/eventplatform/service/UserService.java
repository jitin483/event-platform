package com.addon.eventplatform.service;

import com.addon.eventplatform.dto.OrgRegistrationForm;
import com.addon.eventplatform.entity.Role;
import com.addon.eventplatform.entity.User;
import com.addon.eventplatform.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final com.addon.eventplatform.repository.UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorage;

    public boolean emailExists(String email) { return userRepository.existsByEmailIgnoreCase(email.trim()); }

    @Transactional
    public User registerOrganization(OrgRegistrationForm f) {
        if (emailExists(f.getEmail())) throw new BusinessException("An account with this email already exists.");
        User u = new User();
        u.setOrganizationName(f.getOrganizationName().trim());
        u.setEmail(f.getEmail().trim().toLowerCase());
        u.setPhone(f.getPhone().trim());
        u.setDescription(f.getDescription());
        u.setPassword(passwordEncoder.encode(f.getPassword())); // BCrypt hash, never plain text
        u.setRole(Role.ORG);
        u.setLogoPath(fileStorage.store(f.getLogo(), "logos"));
        User saved = userRepository.save(u);
        log.info("New organization registered: id={}, email={}", saved.getId(), saved.getEmail());
        return saved;
    }
}
