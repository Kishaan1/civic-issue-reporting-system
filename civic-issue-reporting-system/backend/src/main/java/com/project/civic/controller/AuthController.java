package com.project.civic.controller;

import com.project.civic.dto.*;
import com.project.civic.security.CivicUserDetails;
import com.project.civic.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService auth;
    private final AuthenticationManager authManager;
    private final SecurityContextRepository contextRepository;

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.register(r));
    }

    @PostMapping("/login")
    public UserDto login(@Valid @RequestBody LoginRequest r, HttpServletRequest req, HttpServletResponse res) {
        Authentication a = authManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(r.email().trim().toLowerCase(), r.password()));
        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(a);
        SecurityContextHolder.setContext(ctx);
        contextRepository.saveContext(ctx, req, res);        // creates the session
        return auth.get(((CivicUserDetails) a.getPrincipal()).getId());
    }

    @GetMapping("/me")
    public UserDto me(@AuthenticationPrincipal CivicUserDetails me) { return auth.get(me.getId()); }

    @PutMapping("/profile")
    public UserDto profile(@AuthenticationPrincipal CivicUserDetails me, @Valid @RequestBody ProfileRequest r) {
        return auth.updateProfile(me.getId(), r);
    }
}
