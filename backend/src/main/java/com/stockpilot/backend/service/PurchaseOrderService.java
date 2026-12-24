package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.purchaseOrder.PurchaseOrderRequest;
import com.stockpilot.backend.dto.purchaseOrder.PurchaseOrderResponse;

import java.util.List;

public interface PurchaseOrderService {

    PurchaseOrderResponse createPurchaseOrder(
            PurchaseOrderRequest request,
            String createdByEmail
    );

    List<PurchaseOrderResponse> getAllPurchaseOrder();

    PurchaseOrderResponse getPurchaseOrderById(Long id);

    PurchaseOrderResponse receivePurchaseOrder(Long id);

    PurchaseOrderResponse cancelPurchaseOrder(Long id);
}
