package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.category.CategoryRequest;
import com.stockpilot.backend.dto.category.CategoryResponse;
import com.stockpilot.backend.dto.category.CategoryUpdateRequest;
import com.stockpilot.backend.entity.Category;
import com.stockpilot.backend.exception.CategoryInUseException;
import com.stockpilot.backend.exception.CategoryNotFoundException;
import com.stockpilot.backend.exception.DuplicateCategoryException;
import com.stockpilot.backend.repository.CategoryRepository;
import com.stockpilot.backend.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    private final ProductRepository productRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }


    @Override
    public CategoryResponse createCategory(CategoryRequest request) {

        String normalName = request.name().trim();

        if(categoryRepository.existsByNameIgnoreCase(normalName)){
            throw new DuplicateCategoryException(
                    "Category already exists"
            );
        }

        Category category = new Category(
                normalName,
                request.description()
        );

        Category savedCategory = categoryRepository.save(category);

        return new CategoryResponse(
                savedCategory.getId(),
                savedCategory.getName(),
                savedCategory.getDescription()
        );

    }

    @Override
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(category -> new CategoryResponse(
                        category.getId(),
                        category.getName(),
                        category.getDescription()
                ))
                .toList();
    }

    @Override
    public CategoryResponse getCategoryById(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(()->new CategoryNotFoundException(
                        "Category not found" + id
                ));

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription()
        );

    }

    @Override
    public CategoryResponse updateCategory(long id, CategoryUpdateRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(
                        "Category not found with id: " + id
                ));

        String normalizedName = request.name().trim();

        if (!category.getName().equalsIgnoreCase(normalizedName)
                && categoryRepository.existsByNameIgnoreCase(normalizedName)) {

            throw new DuplicateCategoryException(
                    "Category already exists"
            );
        }

        category.setName(normalizedName);
        category.setDescription(request.description());

        Category updatedCategory = categoryRepository.save(category);

        return new CategoryResponse(
                updatedCategory.getId(),
                updatedCategory.getName(),
                updatedCategory.getDescription()
        );
    }

    public void deleteCategory(Long id){
         Category category = categoryRepository.findById(id)
                 .orElseThrow(()-> new CategoryNotFoundException("Category not found with id"+id));

         if(productRepository.existsByCategory_Id(id)){
             throw new CategoryInUseException("can not delete category because products are associated with it ");
         }

         categoryRepository.delete(category);
    }
}
