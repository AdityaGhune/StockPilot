package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.LowStockProductResponse;
import com.stockpilot.backend.entity.Product;
import com.stockpilot.backend.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class InventoryServiceImpl implements InventoryService {

    private final ProductRepository productRepository;

    public InventoryServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    private LowStockProductResponse mapToResponse(Product product) {

        return new LowStockProductResponse(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getQuantityInStock(),
                product.getReorderLevel(),
                product.getSellingPrice()
        );
    }

    @Override
    public List<LowStockProductResponse> getLowStockProducts() {

        return productRepository.findLowStockProducts()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
}
