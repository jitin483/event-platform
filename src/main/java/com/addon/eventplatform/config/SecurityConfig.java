package com.addon.eventplatform.config;

import com.addon.eventplatform.security.AppOAuth2UserService;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Role based access:
 *   public  : home, login, register, /event/** (landing pages), static + uploads
 *   ORG     : /org/**   (each org only sees its own data - enforced again in the services)
 *   ADMIN   : /admin/**
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           ObjectProvider<ClientRegistrationRepository> oauthClients,
                                           AppOAuth2UserService oauth2UserService) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // JSP forwards/includes/error dispatches must not be re-secured (this caused ERR_TOO_MANY_REDIRECTS)
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.INCLUDE, DispatcherType.ERROR).permitAll()
                .requestMatchers("/", "/login", "/register", "/error", "/event/**",
                                 "/uploads/**", "/css/**", "/js/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/org/**").hasRole("ORG")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/post-login", true)
                .failureUrl("/login?error"))
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID"));

        // Google OAuth2 login is switched on only when client credentials are configured (profile "oauth2")
        if (oauthClients.getIfAvailable() != null) {
            http.oauth2Login(oauth -> oauth
                .loginPage("/login")
                .defaultSuccessUrl("/post-login", true)
                .failureUrl("/login?error")
                .userInfoEndpoint(u -> u.userService(oauth2UserService)));
        }
        return http.build();
    }
}
