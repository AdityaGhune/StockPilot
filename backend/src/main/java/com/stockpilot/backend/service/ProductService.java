package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.product.ProductRequest;
import com.stockpilot.backend.dto.product.ProductResponse;
import com.stockpilot.backend.dto.product.ProductUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    Page<ProductResponse> getAllProducts(Pageable pageable);

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductUpdateRequest request);

    void deactivateProduct(Long id);

    Page<ProductResponse> searchAndFilterProducts(
            String search,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    );
}
