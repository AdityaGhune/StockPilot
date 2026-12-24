package com.stockpilot.backend.dto.purchaseOrder;

import com.stockpilot.backend.entity.PurchaseOrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PurchaseOrderResponse(

        Long id,
        Long supplierId,
        String supplierName,
        Long createdById,
        String createdByName,
        LocalDateTime orderDate,
        PurchaseOrderStatus status,
        BigDecimal totalAmount,
        String notes,
        List<PurchaseOrderItemResponse> items

) {}