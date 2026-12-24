package com.stockpilot.backend.dto.purchaseOrder;

import java.math.BigDecimal;

public record PurchaseOrderItemResponse(

        Long id,
        Long productId,
        String productName,
        String sku,
        Integer quantity,
        BigDecimal unitCost,
        BigDecimal lineTotal

) {}