package com.project.civic.controller;

import com.project.civic.dto.*;
import com.project.civic.security.CivicUserDetails;
import com.project.civic.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {
    private final ComplaintService service;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ComplaintDto> create(@AuthenticationPrincipal CivicUserDetails me,
                                               @Valid @ModelAttribute ComplaintForm form) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(me.getId(), form));
    }

    @GetMapping("/my")
    public List<ComplaintDto> mine(@AuthenticationPrincipal CivicUserDetails me, @RequestParam(required = false) String q) {
        return service.mine(me.getId(), q);
    }

    @GetMapping("/my/summary")
    public SummaryDto mySummary(@AuthenticationPrincipal CivicUserDetails me) { return service.mySummary(me.getId()); }

    @GetMapping("/my/notifications")
    public List<NotificationDto> myNotifications(@AuthenticationPrincipal CivicUserDetails me) {
        return service.myNotifications(me.getId());
    }

    @GetMapping("/track/{referenceCode}")
    public ComplaintDto track(@AuthenticationPrincipal CivicUserDetails me, @PathVariable String referenceCode) {
        return service.track(referenceCode, me);
    }

    @GetMapping("/{id}")
    public ComplaintDto get(@AuthenticationPrincipal CivicUserDetails me, @PathVariable Long id) {
        return service.get(id, me);
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<Resource> image(@AuthenticationPrincipal CivicUserDetails me, @PathVariable Long id) {
        Resource r = service.image(id, me);
        String name = String.valueOf(r.getFilename());
        MediaType type = name.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(type).cacheControl(CacheControl.noStore().cachePrivate()).body(r);
    }
}
