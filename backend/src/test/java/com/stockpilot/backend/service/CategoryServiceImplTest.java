package com.stockpilot.backend.service;


import com.stockpilot.backend.dto.CategoryRequest;
import com.stockpilot.backend.dto.CategoryResponse;
import com.stockpilot.backend.dto.CategoryUpdateRequest;
import com.stockpilot.backend.entity.Category;
import com.stockpilot.backend.exception.CategoryInUseException;
import com.stockpilot.backend.exception.DuplicateCategoryException;
import com.stockpilot.backend.repository.CategoryRepository;
import com.stockpilot.backend.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void shouldCreateCategorySuccessfully(){

        CategoryRequest request = new CategoryRequest("Electronics ","This is electronics");

        when(categoryRepository.existsByNameIgnoreCase("Electronics"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse response = categoryService.createCategory(request);

        assertEquals("Electronics", response.name());
        assertEquals("This is electronics", response.description());

        verify(categoryRepository).save(any(Category.class));

    }

    @Test
    void shouldThrowExceptionWhenCategoryAlreadyExists(){

        CategoryRequest request = new CategoryRequest(
                "Electronics",
                "Electronic products"
        );

        when(categoryRepository.existsByNameIgnoreCase("Electronics"))
                .thenReturn(true);

        assertThrows(
                DuplicateCategoryException.class,
                ()->categoryService.createCategory(request)
        );

        verify(categoryRepository,never()).save(any(Category.class));
    }

    @Test
    void shouldReturnAllCategories(){

        List<Category> categories = List.of(
                new Category("electronics","electronic products"),
                new Category("furniture","furniture products")
        );

        when(categoryRepository.findAll()).thenReturn(categories);

        List<CategoryResponse> response= categoryService.getAllCategories();

        assertEquals(2,response.size());
        assertEquals("electronics",response.get(0).name());
        assertEquals("furniture",response.get(1).name());

        verify(categoryRepository).findAll();
    }

    @Test
    void shouldReturnCategoryById(){

        Category category = new Category(
                "electronics",
                "electronic items"
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        CategoryResponse response = categoryService.getCategoryById(1L);

        assertEquals("electronics", response.name());
        assertEquals("electronic items", response.description());

        verify(categoryRepository).findById(1L);
    }

    @Test
    void shouldUpdateCategorySuccessfully(){

        Category category = new Category(
                "Electronics",
                "old description"
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(categoryRepository.existsByNameIgnoreCase("electronics devices"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryUpdateRequest request = new CategoryUpdateRequest(
                "electronics devices",
                "new description"
        );

        CategoryResponse response = categoryService.updateCategory(1L,request);

        assertEquals("electronics devices", response.name());
        assertEquals("new description", response.description());

        verify(categoryRepository).save(any(Category.class));

    }

    @Test
    void shouldDeleteCategorySuccessfully(){

        Category category = new Category(
                "Electronics",
                "old description"
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.existsByCategory_Id(1L))
                .thenReturn(false);

        categoryService.deleteCategory(1L);

        verify(categoryRepository).delete(category);

    }

    void shouldThrowExceptionWhenDeletingCategoryInUs(){

        Category category = new Category(
                "Electronics",
                "Electronic products"
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.existsByCategory_Id(1L))
                .thenReturn(true);

        assertThrows(
                CategoryInUseException.class,
                ()->categoryService.deleteCategory(1L)
        );

        verify(categoryRepository,never()).delete(any(Category.class));
    }

}
