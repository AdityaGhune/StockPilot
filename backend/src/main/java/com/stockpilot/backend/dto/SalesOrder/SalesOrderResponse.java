package com.stockpilot.backend.dto.SalesOrder;

import com.stockpilot.backend.entity.SalesOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SalesOrderResponse(
        Long id,
        Long customerId,
        String customerName,
        Long createdById,
        String createdByName,
        LocalDateTime orderDate,
        SalesOrderStatus status,
        BigDecimal totalAmount,
        String notes,
        List<SalesOrderItemResponse> items
) {
}
