package com.project.civic.service;

import com.project.civic.dto.*;
import com.project.civic.entity.*;
import com.project.civic.exception.ApiException;
import com.project.civic.repository.*;
import com.project.civic.security.CivicUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ComplaintService {
    private final ComplaintRepository complaints;
    private final ComplaintUpdateRepository updates;
    private final UserRepository users;
    private final FileStorageService storage;

    // ---------- citizen operations ----------

    @Transactional
    public ComplaintDto create(Long userId, ComplaintForm f) {
        User u = users.findById(userId).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        String file = storage.store(f.getImage());
        Complaint c = new Complaint();
        c.setUser(u);
        c.setTitle(f.getTitle().trim());
        c.setCategory(f.getCategory());
        c.setDescription(f.getDescription().trim());
        c.setLocationText(f.getLocation().trim());
        c.setImagePath(file);
        c.setStatus(Status.PENDING);
        c.setReferenceCode("TMP-" + UUID.randomUUID());          // replaced below once the DB id exists
        c = complaints.saveAndFlush(c);
        // Primary key is unique => reference number is guaranteed unique. e.g. CIVIC-2026-00001
        c.setReferenceCode(String.format("CIVIC-%d-%05d", Year.now().getValue(), c.getId()));
        log(c, u, null, Status.PENDING, "Complaint submitted");
        return toDto(c, true);
    }

    @Transactional(readOnly = true)
    public List<ComplaintDto> mine(Long userId, String q) {
        return complaints.searchMine(userId, like(q)).stream().map(c -> toDto(c, false)).toList();
    }

    @Transactional(readOnly = true)
    public SummaryDto mySummary(Long userId) { return summarize(complaints.countByStatusForUser(userId)); }

    @Transactional(readOnly = true)
    public List<NotificationDto> myNotifications(Long userId) {
        return updates.findTop15ByComplaint_User_IdOrderByUpdatedAtDescIdDesc(userId).stream()
                .map(u -> new NotificationDto(
                        u.getId(), u.getComplaint().getId(), u.getComplaint().getReferenceCode(),
                        u.getComplaint().getTitle(),
                        u.getPreviousStatus() != null ? u.getPreviousStatus().name() : null,
                        u.getNewStatus().name(), u.getRemarks(),
                        u.getUpdatedBy().getRole().name(), u.getUpdatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ComplaintDto get(Long id, CivicUserDetails me) {
        return toDto(authorize(find(id), me), true);
    }

    @Transactional(readOnly = true)
    public ComplaintDto track(String ref, CivicUserDetails me) {
        Complaint c = complaints.findByReferenceCode(ref.trim().toUpperCase())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No complaint found with this reference number"));
        return toDto(authorize(c, me), true);
    }

    @Transactional(readOnly = true)
    public Resource image(Long id, CivicUserDetails me) {
        Complaint c = authorize(find(id), me);
        if (c.getImagePath() == null) throw new ApiException(HttpStatus.NOT_FOUND, "This complaint has no photograph");
        return storage.load(c.getImagePath());
    }

    // ---------- admin operations ----------

    @Transactional(readOnly = true)
    public List<ComplaintDto> adminList(String q, Category category, Status status) {
        return complaints.searchAll(status, category, like(q)).stream().map(c -> toDto(c, false)).toList();
    }

    @Transactional(readOnly = true)
    public ComplaintDto adminGet(Long id) { return toDto(find(id), true); }

    /** Status change + history row happen in one transaction. */
    @Transactional
    public ComplaintDto updateStatus(Long id, Long adminId, StatusUpdateRequest r) {
        Complaint c = find(id);
        User admin = users.findById(adminId).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        String remarks = r.remarks() == null || r.remarks().isBlank() ? null : r.remarks().trim();
        Status prev = c.getStatus();
        if (r.status() == prev && remarks == null)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a different status or add a remark");
        if (r.status() == Status.REJECTED && remarks == null)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Remarks are required when rejecting a complaint");
        c.setStatus(r.status());
        c.setUpdatedAt(LocalDateTime.now());
        log(c, admin, prev, r.status(), remarks);
        return toDto(c, true);
    }

    @Transactional(readOnly = true)
    public SummaryDto summary() { return summarize(complaints.countByStatus()); }

    @Transactional(readOnly = true)
    public AnalyticsDto analytics() {
        Map<String, Long> byCat = new LinkedHashMap<>();
        for (Category c : Category.values()) byCat.put(c.getLabel(), 0L);
        for (Object[] row : complaints.countByCategory()) byCat.put(((Category) row[0]).getLabel(), (Long) row[1]);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (Status s : Status.values()) byStatus.put(s.getLabel(), 0L);
        for (Object[] row : complaints.countByStatus()) byStatus.put(((Status) row[0]).getLabel(), (Long) row[1]);

        Map<String, Long> days = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) days.put(today.minusDays(i).toString(), 0L);
        for (Complaint c : complaints.findByCreatedAtAfter(today.minusDays(6).atStartOfDay()))
            days.merge(c.getCreatedAt().toLocalDate().toString(), 1L, Long::sum);
        return new AnalyticsDto(byCat, byStatus, days);
    }

    // ---------- helpers ----------

    private Complaint find(Long id) {
        return complaints.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Complaint not found"));
    }

    /** Ownership check: citizens only see their own complaints; admins see all. */
    private Complaint authorize(Complaint c, CivicUserDetails me) {
        if (!me.isAdmin() && !c.getUser().getId().equals(me.getId()))
            throw new ApiException(HttpStatus.FORBIDDEN, "You are not allowed to view this complaint");
        return c;
    }

    private void log(Complaint c, User by, Status prev, Status next, String remarks) {
        ComplaintUpdate u = new ComplaintUpdate();
        u.setComplaint(c);
        u.setUpdatedBy(by);
        u.setPreviousStatus(prev);
        u.setNewStatus(next);
        u.setRemarks(remarks);
        u.setUpdatedAt(LocalDateTime.now());
        updates.save(u);
    }

    private static String like(String q) {
        return q == null || q.isBlank() ? null : "%" + q.trim().toLowerCase() + "%";
    }

    private static SummaryDto summarize(List<Object[]> rows) {
        Map<Status, Long> m = new EnumMap<>(Status.class);
        for (Object[] r : rows) m.put((Status) r[0], (Long) r[1]);
        long p = m.getOrDefault(Status.PENDING, 0L), ur = m.getOrDefault(Status.UNDER_REVIEW, 0L),
             ip = m.getOrDefault(Status.IN_PROGRESS, 0L), rs = m.getOrDefault(Status.RESOLVED, 0L),
             rj = m.getOrDefault(Status.REJECTED, 0L);
        return new SummaryDto(p + ur + ip + rs + rj, p, ur, ip, rs, rj);
    }

    private ComplaintDto toDto(Complaint c, boolean withHistory) {
        List<UpdateDto> history = null;
        if (withHistory) {
            history = updates.findByComplaint_IdOrderByUpdatedAtAscIdAsc(c.getId()).stream()
                    .map(u -> new UpdateDto(u.getId(),
                            u.getPreviousStatus() == null ? null : u.getPreviousStatus().name(),
                            u.getNewStatus().name(), u.getRemarks(), u.getUpdatedBy().getName(),
                            u.getUpdatedBy().getRole().name(), u.getUpdatedAt()))
                    .toList();
        }
        return new ComplaintDto(c.getId(), c.getReferenceCode(), c.getTitle(), c.getCategory().name(),
                c.getCategory().getLabel(), c.getDescription(), c.getLocationText(), c.getImagePath() != null,
                c.getStatus().name(), c.getStatus().getLabel(), c.getUser().getName(), c.getUser().getEmail(),
                c.getCreatedAt(), c.getUpdatedAt(), history);
    }
}
