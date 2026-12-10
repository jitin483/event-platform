package com.addon.eventplatform.security;

import com.addon.eventplatform.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Logged-in user for BOTH form login (UserDetails) and Google login (OAuth2User). */
public class AppPrincipal implements UserDetails, OAuth2User {
    @Getter private final Long id;
    private final String email;
    private final String password;
    @Getter private final String displayName;
    private final boolean enabled;
    private final List<GrantedAuthority> authorities;
    private final Map<String, Object> attributes;

    private AppPrincipal(User u, Map<String, Object> attributes) {
        this.id = u.getId();
        this.email = u.getEmail();
        this.password = u.getPassword();
        this.displayName = u.getOrganizationName();
        this.enabled = u.isActive();
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()));
        this.attributes = attributes == null ? Map.of() : attributes;
    }

    public static AppPrincipal of(User user) { return new AppPrincipal(user, null); }
    public static AppPrincipal of(User user, Map<String, Object> attributes) { return new AppPrincipal(user, attributes); }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return email; }
    @Override public boolean isEnabled() { return enabled; }
    @Override public Map<String, Object> getAttributes() { return attributes; }
    @Override public String getName() { return email; }

	@Override
	public boolean isAccountNonExpired() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean isAccountNonLocked() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		// TODO Auto-generated method stub
		return false;
	}
}
