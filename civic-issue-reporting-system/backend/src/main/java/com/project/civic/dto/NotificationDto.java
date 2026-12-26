package com.project.civic.dto;

import java.time.LocalDateTime;

public record NotificationDto(Long id, Long complaintId, String referenceCode, String title,
                              String previousStatus, String newStatus, String remarks,
                              String updatedByRole, LocalDateTime updatedAt) {}
