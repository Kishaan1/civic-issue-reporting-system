package com.project.civic.service;

import com.project.civic.dto.*;
import com.project.civic.entity.*;
import com.project.civic.exception.ApiException;
import com.project.civic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public static UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getName(), u.getEmail(), u.getRole().name(), u.getCreatedAt());
    }

    @Transactional
    public UserDto register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        User u = new User();
        u.setName(r.name().trim());
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(r.password()));
        u.setRole(Role.CITIZEN);          // role is never taken from the client
        return toDto(users.save(u));
    }

    @Transactional(readOnly = true)
    public UserDto get(Long id) {
        return toDto(users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found")));
    }

    @Transactional
    public UserDto updateProfile(Long id, ProfileRequest r) {
        User u = users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        u.setName(r.name().trim());
        return toDto(u);
    }
}
