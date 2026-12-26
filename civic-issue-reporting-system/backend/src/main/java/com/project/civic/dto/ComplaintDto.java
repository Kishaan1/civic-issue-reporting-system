package com.project.civic.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ComplaintDto(Long id, String referenceCode, String title, String category, String categoryLabel,
                           String description, String location, boolean hasImage, String status, String statusLabel,
                           String citizenName, String citizenEmail, LocalDateTime createdAt, LocalDateTime updatedAt,
                           List<UpdateDto> history) {}
