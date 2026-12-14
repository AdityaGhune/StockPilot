package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.ProductRequest;
import com.stockpilot.backend.dto.ProductResponse;
import com.stockpilot.backend.dto.ProductUpdateRequest;
import com.stockpilot.backend.entity.Category;
import com.stockpilot.backend.entity.Product;
import com.stockpilot.backend.exception.CategoryNotFoundException;
import com.stockpilot.backend.exception.DuplicateProductException;
import com.stockpilot.backend.exception.ProductNotFoundException;
import com.stockpilot.backend.repository.CategoryRepository;
import com.stockpilot.backend.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product createProduct(Category category) {
        return new Product(
                "Samsung Monitor",
                "SAM-101",
                "24 inch monitor",
                new BigDecimal("8000.00"),
                new BigDecimal("10000.00"),
                category
        );
    }


    @Test
    void ShouldCreateProductSuccessfully(){

        Category category = new Category(
                "Electronics",
                "Electronic Products"
        );

        ProductRequest request = new ProductRequest(
                "Samsung Monitor",
                " 24 inch monitor ",
                "SAM-101",
                new BigDecimal("8000.00"),
                new BigDecimal("10000.00"),
                1L,
                5
        );

        when(productRepository.existsBySkuIgnoreCase("SAM-101"))
                .thenReturn(false);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = productService.createProduct(request);


        assertEquals("Samsung Monitor", response.name());
        assertEquals("SAM-101", response.sku());
        assertEquals("Electronics", response.categoryName());
        assertEquals(5, response.reorderLevel());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void ShouldThrowExceptionWhenSkuAlreadyExists(){

        ProductRequest request = new ProductRequest(
                "Samsung Monitor",
                "24 inch monitor",
                "SAM-101",
                new BigDecimal("8000.00"),
                new BigDecimal("10000.00"),
                1L,
                5
        );

        when(productRepository.existsBySkuIgnoreCase("SAM-101"))
                .thenReturn(true);

        assertThrows(
                DuplicateProductException.class,
                ()->productService.createProduct(request)
        );

        verify(categoryRepository, never()).findById(any());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void ShouldThrowExceptionWhenCategoryNotExists(){

        ProductRequest request = new ProductRequest(
                "Samsung Monitor",
                "24 inch monitor",
                "SAM-101",
                new BigDecimal("8000.00"),
                new BigDecimal("10000.00"),
                999L,
                5
        );

        when(productRepository.existsBySkuIgnoreCase("SAM-101"))
                .thenReturn(false);

        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                CategoryNotFoundException.class,
                ()-> productService.createProduct(request)
        );

        verify(productRepository,never()).save(any(Product.class));
    }

    @Test
    void shouldReturnAllProducts() {

        Category category = new Category(
                "Electronics", "Electronic products"
        );

        Product product = new Product(
                "Samsung Monitor",
                "SAM-101",
                "24 inch monitor",
                new BigDecimal("8000.00"),
                new BigDecimal("10000.00"),
                category
        );

        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                PageRequest.of(0, 10),
                1
        );

        when(productRepository.findAllByActiveTrue(PageRequest.of(0,10)))
                .thenReturn(productPage);

            Page<ProductResponse> responses =
                productService.getAllProducts(PageRequest.of(0,10));

        assertEquals(1, responses.getTotalElements());
        assertEquals("Samsung Monitor", responses.getContent().get(0).name());
        assertEquals("SAM-101", responses.getContent().get(0).sku());
        assertEquals("Electronics", responses.getContent().get(0).categoryName());

        verify(productRepository).findAllByActiveTrue(PageRequest.of(0,10));
    }

    @Test
    void shouldReturnProductById() {

        Category category = new Category(
                "Electronics", "Electronic products"
        );

        Product product = new Product(
                "Samsung Monitor",
                "SAM-101",
                "24 inch monitor",
                new BigDecimal("8000.00"),
                new BigDecimal("10000.00"),
                category
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        ProductResponse response =
                productService.getProductById(1L);

        assertEquals("Samsung Monitor", response.name());
        assertEquals("SAM-101", response.sku());
        assertEquals("Electronics", response.categoryName());

        verify(productRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.getProductById(999L)
        );

        verify(productRepository).findById(999L);
    }

    @Test
    void ShouldUpdateProductSuccessfully(){
        Category category = new Category(
                "Electronics",
                "Electronic Products"
        );
        Product product = createProduct(category);

        ProductUpdateRequest updateRequest = new ProductUpdateRequest( "Samsung 27 Inch Monitor",
                "SAM-101",
                "Updated monitor",
                new BigDecimal("9000.00"),
                new BigDecimal("12000.00"),
                1L,
                10);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.existsBySkuIgnoreCaseAndIdNot(
                "SAM-101", 1L))
                .thenReturn(false);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response =
                productService.updateProduct(1L, updateRequest);

        assertEquals("Samsung 27 Inch Monitor", response.name());
        assertEquals("SAM-101", response.sku());
        assertEquals("Updated monitor", response.description());
        assertEquals(10, response.reorderLevel());
        assertEquals(0, response.quantityInStock());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingWithDuplicateSku() {

        Category category = new Category(
                "Electronics", "Electronic products"
        );

        Product product = createProduct(category);

        ProductUpdateRequest request = new ProductUpdateRequest(
                "Samsung Monitor",
                "SAM-102",
                "Monitor",
                new BigDecimal("8000.00"),
                new BigDecimal("10000.00"),
                1L,
                5
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.existsBySkuIgnoreCaseAndIdNot(
                "SAM-102", 1L))
                .thenReturn(true);

        assertThrows(
                DuplicateProductException.class,
                () -> productService.updateProduct(1L, request)
        );

        verify(productRepository, never()).save(any(Product.class));
    }
    @Test
    void shouldThrowExceptionWhenUpdatingWithInvalidCategory() {

        Category category = new Category(
                "Electronics", "Electronic products"
        );

        Product product = createProduct(category);

        ProductUpdateRequest request = new ProductUpdateRequest(
                "Samsung Monitor",
                "SAM-101",
                "Monitor",
                new BigDecimal("8000.00"),
                new BigDecimal("10000.00"),
                999L,
                5
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.existsBySkuIgnoreCaseAndIdNot(
                "SAM-101", 1L))
                .thenReturn(false);

        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                CategoryNotFoundException.class,
                () -> productService.updateProduct(1L, request)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingProduct() {

        ProductUpdateRequest request = new ProductUpdateRequest(
                "Samsung Monitor",
                "SAM-101",
                "Monitor",
                new BigDecimal("8000.00"),
                new BigDecimal("10000.00"),
                1L,
                5
        );

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.updateProduct(999L, request)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldDeactivateProductSuccessfully() {

        Category category = new Category(
                "Electronics", "Electronic products"
        );

        Product product = createProduct(category);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        productService.deactivateProduct(1L);

        assertFalse(product.isActive());

        verify(productRepository).save(product);
    }

    @Test
    void shouldThrowExceptionWhenDeactivatingNonExistingProduct() {

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.deactivateProduct(999L)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldSearchAndFilterProducts() {

        Category category = new Category(
                "Electronics", "Electronic products"
        );

        Product product = createProduct(category);

        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                PageRequest.of(0, 10),
                1
        );

        when(productRepository.searchAndFilterProducts(
                "samsung",
                1L,
                new BigDecimal("5000"),
                new BigDecimal("15000"),
                PageRequest.of(0,10)
        )).thenReturn(productPage);

        Page<ProductResponse> responses =
                productService.searchAndFilterProducts(
                        "samsung",
                        1L,
                        new BigDecimal("5000"),
                        new BigDecimal("15000"),
                        PageRequest.of(0,10)
                );

        assertEquals(1, responses.getTotalElements());
        assertEquals("Samsung Monitor", responses.getContent().get(0).name());
        assertEquals("SAM-101", responses.getContent().get(0).sku());

        verify(productRepository).searchAndFilterProducts(
                "samsung",
                1L,
                new BigDecimal("5000"),
                new BigDecimal("15000"),
                PageRequest.of(0,10)
        );
    }

    @Test
    void shouldReturnEmptyListWhenNoProductsMatch() {

        when(productRepository.searchAndFilterProducts(
                "unknown", null, null, null,null
        )).thenReturn(Page.empty());

        Page<ProductResponse> responses =
                productService.searchAndFilterProducts(
                        "unknown", null, null, null,null
                );

        assertTrue(responses.isEmpty());
    }

}
