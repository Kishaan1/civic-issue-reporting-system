package com.project.civic.dto;

import com.project.civic.entity.Status;
import jakarta.validation.constraints.*;

public record StatusUpdateRequest(
        @NotNull(message = "A valid status is required") Status status,
        @Size(max = 1000, message = "Remarks must be at most 1000 characters") String remarks) {}
