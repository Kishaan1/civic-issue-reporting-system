package com.project.civic.security;

import com.project.civic.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/** Lightweight principal stored in the HTTP session. */
public class CivicUserDetails implements UserDetails, Serializable {
    private final Long id;
    private final String email;
    private final String passwordHash;
    private final String role;

    public CivicUserDetails(User u) {
        this.id = u.getId();
        this.email = u.getEmail();
        this.passwordHash = u.getPasswordHash();
        this.role = u.getRole().name();
    }

    public Long getId() { return id; }
    public boolean isAdmin() { return "ADMIN".equals(role); }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return List.of(new SimpleGrantedAuthority("ROLE_" + role)); }
    @Override public String getPassword() { return passwordHash; }
    @Override public String getUsername() { return email; }
}
