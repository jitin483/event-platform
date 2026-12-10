package com.addon.eventplatform.security;

import com.addon.eventplatform.entity.Role;
import com.addon.eventplatform.entity.User;
import com.addon.eventplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** After Google login: find the organization by email or create it (role ORG). */
@Service
@RequiredArgsConstructor
@Slf4j
public class AppOAuth2UserService extends DefaultOAuth2UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User oauthUser = super.loadUser(request);
        String email = oauthUser.getAttribute("email");
        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException(new OAuth2Error("email_missing"), "Google did not return an email");
        }
        User user = userRepository.findByEmailIgnoreCase(email).orElseGet(() -> createOrganization(oauthUser, email));
        if (!user.isActive()) {
            throw new OAuth2AuthenticationException(new OAuth2Error("account_disabled"), "Account is deactivated");
        }
        log.info("OAuth2 login for {}", email);
        return AppPrincipal.of(user, oauthUser.getAttributes());
    }

    private User createOrganization(OAuth2User oauthUser, String email) {
        User u = new User();
        String name = oauthUser.getAttribute("name");
        u.setOrganizationName(name == null || name.isBlank() ? email : name);
        u.setEmail(email.toLowerCase());
        u.setPassword(passwordEncoder.encode(UUID.randomUUID().toString())); // unusable random password
        u.setRole(Role.ORG);
        u.setAuthProvider("GOOGLE");
        log.info("Creating organization from Google login: {}", email);
        return userRepository.save(u);
    }
}
