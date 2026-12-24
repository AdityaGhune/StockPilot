package com.stockpilot.backend.dto.purchaseOrder;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record PurchaseOrderRequest(

        @NotNull(message = "Supplier ID is required")
        @Positive(message = "Supplier ID must be positive")
        Long supplierId,

        @NotEmpty(message = "Purchase order must contain at least one item")
        @Size(max = 100, message = "Maximum 100 items allowed per order")
        List<@Valid PurchaseOrderItemRequest> items,

        @Size(max = 500, message = "Notes cannot exceed 500 characters")
        String notes

) {}
