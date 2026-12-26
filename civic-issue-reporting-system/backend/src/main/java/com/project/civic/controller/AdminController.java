package com.project.civic.controller;

import com.project.civic.dto.*;
import com.project.civic.entity.*;
import com.project.civic.repository.UserRepository;
import com.project.civic.security.CivicUserDetails;
import com.project.civic.service.AuthService;
import com.project.civic.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** All routes here are restricted to ROLE_ADMIN in SecurityConfig. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final ComplaintService service;
    private final UserRepository users;

    @GetMapping("/complaints")
    public List<ComplaintDto> list(@RequestParam(required = false) String q,
                                   @RequestParam(required = false) Category category,
                                   @RequestParam(required = false) Status status) {
        return service.adminList(q, category, status);
    }

    @GetMapping("/complaints/{id}")
    public ComplaintDto get(@PathVariable Long id) { return service.adminGet(id); }

    @PatchMapping("/complaints/{id}/status")
    public ComplaintDto updateStatus(@AuthenticationPrincipal CivicUserDetails admin, @PathVariable Long id,
                                     @Valid @RequestBody StatusUpdateRequest r) {
        return service.updateStatus(id, admin.getId(), r);
    }

    @GetMapping("/summary")
    public SummaryDto summary() { return service.summary(); }

    @GetMapping("/analytics")
    public AnalyticsDto analytics() { return service.analytics(); }

    @GetMapping("/users")
    public List<UserDto> listUsers() {
        return users.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream().map(AuthService::toDto).toList();
    }
}
