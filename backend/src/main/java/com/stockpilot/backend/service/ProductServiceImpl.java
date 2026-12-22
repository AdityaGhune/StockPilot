package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.product.ProductRequest;
import com.stockpilot.backend.dto.product.ProductResponse;
import com.stockpilot.backend.dto.product.ProductUpdateRequest;
import com.stockpilot.backend.entity.Category;
import com.stockpilot.backend.entity.Product;
import com.stockpilot.backend.exception.CategoryNotFoundException;
import com.stockpilot.backend.exception.DuplicateProductException;
import com.stockpilot.backend.exception.ProductNotFoundException;
import com.stockpilot.backend.repository.CategoryRepository;
import com.stockpilot.backend.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductServiceImpl(ProductRepository productRepository,
                              CategoryRepository categoryRepository){
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    private ProductResponse mapToResponse(Product product) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getDescription(),
                product.getPurchasePrice(),
                product.getSellingPrice(),
                product.getQuantityInStock(),
                product.getReorderLevel(),
                product.isActive(),
                product.getCategory().getId(),
                product.getCategory().getName()
        );
    }


    @Override
    public ProductResponse createProduct(ProductRequest request) {

        String normalizedSku = request.sku().trim().toUpperCase();

        if (productRepository.existsBySkuIgnoreCase(normalizedSku)){
            throw new DuplicateProductException(
                    "The product with this sku already exists"
            );
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(()->new CategoryNotFoundException(
                        "Category not found with id " + request.categoryId()
                ));
        Product product = new Product(
                request.name().trim(),
                normalizedSku,
                request.description(),
                request.purchasePrice(),
                request.sellingPrice(),
                category
        );

        product.setReorderLevel(request.reorderLevel());

        Product savedProduct = productRepository.save(product);

        return mapToResponse(savedProduct);
    }

    @Override
    @Transactional
    public Page<ProductResponse> getAllProducts(Pageable pageable) {

        return productRepository.findAllByActiveTrue(pageable)
                .map(this::mapToResponse);
    }

    @Override
    @Transactional
    public ProductResponse getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(()-> new ProductNotFoundException(
                        "Product not found with id " +id
                ));

        return mapToResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductUpdateRequest request) {

        Product product = productRepository.findById(id)
                .orElseThrow(()->new ProductNotFoundException(
                        "not product found with id: " +id
                ));

        String normalizedSku = request.sku().trim().toUpperCase();


        if (productRepository.existsBySkuIgnoreCaseAndIdNot(
                normalizedSku, id)) {

            throw new DuplicateProductException(
                    "Another product already uses this SKU"
            );
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(()-> new CategoryNotFoundException
                        ("Category not found with id: " + request.categoryId()));

        product.setName(request.name().trim());
        product.setSku(normalizedSku);
        product.setDescription(request.description());
        product.setPurchasePrice(request.purchasePrice());
        product.setSellingPrice(request.sellingPrice());
        product.setCategory(category);
        product.setReorderLevel(request.reorderLevel());

        Product updatedProduct = productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    @Override
    public void deactivateProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(()->new ProductNotFoundException(
                        "Product not found with id : "+id));

        product.setActive(false);

        productRepository.save(product);
    }

    @Override
    @Transactional
    public Page<ProductResponse> searchAndFilterProducts(
            String search,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable) {

        if (search != null && search.isBlank()) {
            search = null;
        }

        return productRepository.searchAndFilterProducts(
                        search,
                        categoryId,
                        minPrice,
                        maxPrice,
                        pageable
                )
                .map(this::mapToResponse);
    }

}
