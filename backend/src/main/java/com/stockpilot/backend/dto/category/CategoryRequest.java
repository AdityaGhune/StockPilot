package com.stockpilot.backend.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(

        @NotBlank(message = "Category name is required")
        @Size(max = 100, message = "be less than 100")
        String name,

        @Size(max = 500, message = "be less than 500")
        String description
) {
}
