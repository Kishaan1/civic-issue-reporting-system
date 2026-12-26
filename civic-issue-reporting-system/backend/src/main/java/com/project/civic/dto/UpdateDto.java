package com.project.civic.dto;

import java.time.LocalDateTime;

public record UpdateDto(Long id, String previousStatus, String newStatus, String remarks,
                        String updatedBy, String updatedByRole, LocalDateTime updatedAt) {}
