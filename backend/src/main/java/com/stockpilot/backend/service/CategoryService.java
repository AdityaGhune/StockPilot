package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.category.CategoryRequest;
import com.stockpilot.backend.dto.category.CategoryResponse;
import com.stockpilot.backend.dto.category.CategoryUpdateRequest;

import java.util.List;

public interface CategoryService {

    CategoryResponse createCategory(CategoryRequest request);

    List<CategoryResponse> getAllCategories();

    CategoryResponse getCategoryById(Long id);

    CategoryResponse updateCategory(long id, CategoryUpdateRequest request);

    void deleteCategory(Long id);
}
