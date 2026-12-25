package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.LowStockProductResponse;

import java.util.List;

public interface InventoryService {

    List<LowStockProductResponse> getLowStockProducts();
}
