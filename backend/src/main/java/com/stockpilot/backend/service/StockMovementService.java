package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.StockMovementResponse;

import java.util.List;

public interface StockMovementService {

    List<StockMovementResponse> getAllStockMovements();

    List<StockMovementResponse> getStockMovementsByProduct(Long productId);
}
