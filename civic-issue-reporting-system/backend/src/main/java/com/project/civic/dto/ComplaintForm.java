package com.project.civic.dto;

import com.project.civic.entity.Category;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter @Setter
public class ComplaintForm {
    @NotNull(message = "Please select a category")
    private Category category;

    @NotBlank(message = "Title is required")
    @Size(min = 5, max = 150, message = "Title must be 5-150 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 2000, message = "Description must be 10-2000 characters")
    private String description;

    @NotBlank(message = "Location is required")
    @Size(min = 3, max = 255, message = "Location must be 3-255 characters")
    private String location;

    private MultipartFile image;
}
