
package com.stockpilot.backend.dto.supplier;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SupplierRequest(

        @NotBlank(message = "Supplier name is required")
        @Size(max = 150, message = "Supplier name cannot exceed 150 characters")
        String name,

        @Size(max = 100)
        String contactPerson,

        @Email(message = "Invalid email address")
        @Size(max = 150)
        String email,

        @Size(max = 20)
        String phone,

        @Size(max = 500)
        String address

) {
}
