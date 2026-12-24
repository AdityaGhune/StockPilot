package com.stockpilot.backend.dto.SalesOrder;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SalesOrderRequest(
        @NotNull(message = "Customer ID is required")
        @Positive(message = "Customer ID must be positive")
        Long customerId,

        @NotEmpty(message = "Sales order must contain at least one item")
        @Size(max = 100, message = "Maximum 100 items allowed per order")
        List<@Valid SalesOrderItemRequest> items,

        @Size(max = 500, message = "Notes cannot exceed 500 characters")
        String notes
) {
}
