package com.project.civic.dto;

import jakarta.validation.constraints.*;

public record ProfileRequest(
        @NotBlank(message = "Name is required") @Size(min = 2, max = 100, message = "Name must be 2-100 characters") String name) {}
