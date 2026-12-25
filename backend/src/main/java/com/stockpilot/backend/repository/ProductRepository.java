package com.stockpilot.backend.repository;

import com.stockpilot.backend.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {


    Optional<Product> findBySku(String sku);

    Boolean existsBySku(String sku);

    Boolean existsByCategory_Id(Long categoryId);

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);



    @Query("""
        SELECT p FROM Product p
        WHERE p.active = true
        AND (
            :search IS NULL OR
            LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :search, '%'))
        )
        AND (:categoryId IS NULL OR p.category.id = :categoryId)
        AND (:minPrice IS NULL OR p.sellingPrice >= :minPrice)
        AND (:maxPrice IS NULL OR p.sellingPrice <= :maxPrice)
        """)
    Page<Product> searchAndFilterProducts(
            String search,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    );


    Page<Product> findAllByActiveTrue(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);

    @Query("""
       SELECT p FROM Product p
       WHERE p.active = true
       AND p.quantityInStock <= p.reorderLevel
       ORDER BY p.quantityInStock ASC
       """)
    List<Product> findLowStockProducts();

}
