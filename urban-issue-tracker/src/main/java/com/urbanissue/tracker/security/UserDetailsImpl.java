// security/UserDetailsImpl.java

package com.urbanissue.tracker.security;
 
import com.urbanissue.tracker.entity.User;

import org.springframework.security.core.GrantedAuthority;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

import java.util.List;
 
public class UserDetailsImpl implements UserDetails {
 
    private final Long id;

    private final String email;

    private final String password;

    private final String role;

    private final boolean mustChangePassword;

    private final boolean active;

    private final Collection<? extends GrantedAuthority> authorities;
 
    public UserDetailsImpl(User user) {

        this.id = user.getId();

        this.email = user.getEmail();

        this.password = user.getPassword();

        this.role = user.getRole().name();

        this.mustChangePassword = Boolean.TRUE.equals(user.getMustChangePassword());

        this.active = user.getStatus().name().equals("ACTIVE");

        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

    }
 
    public Long getId() { return id; }

    public String getRole() { return role; }

    public boolean isMustChangePassword() { return mustChangePassword; }
 
    @Override public String getUsername() { return email; }

    @Override public String getPassword() { return password; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }

    @Override public boolean isAccountNonExpired() { return true; }

    @Override public boolean isAccountNonLocked() { return active; }

    @Override public boolean isCredentialsNonExpired() { return true; }

    @Override public boolean isEnabled() { return active; }

}
 