package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.StockMovementResponse;
import com.stockpilot.backend.entity.StockMovement;
import com.stockpilot.backend.entity.StockMovementType;
import com.stockpilot.backend.repository.StockMovementRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class StockMovementServiceImpl implements StockMovementService{

    private final StockMovementRepository stockMovementRepository;

    public StockMovementServiceImpl(StockMovementRepository stockMovementRepository) {
        this.stockMovementRepository = stockMovementRepository;
    }

    private StockMovementResponse mapToResponse(StockMovement movement) {

        return new StockMovementResponse(
                movement.getId(),
                movement.getProduct().getId(),
                movement.getProduct().getName(),
                movement.getProduct().getSku(),
                movement.getMovementType(),
                movement.getQuantity(),
                movement.getReferenceType(),
                movement.getReferenceId(),
                movement.getCreatedBy().getId(),
                movement.getCreatedBy().getName(),
                movement.getCreatedAt(),
                movement.getNotes()
        );
    }
    @Override
    public List<StockMovementResponse> getAllStockMovements() {
        return stockMovementRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<StockMovementResponse> getStockMovementsByProduct(Long productId) {
        return stockMovementRepository
                .findByProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
}
