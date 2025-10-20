package com.sona.trackwise.service;

import com.sona.trackwise.dto.CategoryRequest;
import com.sona.trackwise.dto.CategoryResponse;
import com.sona.trackwise.dto.CategoryWithSubcategoriesResponse;
import com.sona.trackwise.dto.SubcategoryResponse;
import com.sona.trackwise.entity.Category;
import com.sona.trackwise.entity.Subcategory;
import com.sona.trackwise.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<CategoryWithSubcategoriesResponse> getAllCategoriesWithSubcategories() {
        return categoryRepository.findAllWithSubcategories().stream()
                .map(this::toCategoryWithSubcategoriesResponse)
                .collect(Collectors.toList());
    }

    public CategoryResponse getCategoryById(Integer id) {
        return categoryRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateCategory(Integer id, CategoryRequest request) {
        return categoryRepository.findById(id)
                .map(category -> {
                    category.setName(request.getName());
                    category.setDescription(request.getDescription());
                    return toResponse(categoryRepository.save(category));
                })
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));
    }

    @Transactional
    public void deleteCategory(Integer id) {
        if (!categoryRepository.existsById(id)) {
            throw new EntityNotFoundException("Category not found with id: " + id);
        }
        categoryRepository.deleteById(id);
    }

    private CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .categoryId(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }

    private CategoryWithSubcategoriesResponse toCategoryWithSubcategoriesResponse(Category category) {
        List<SubcategoryResponse> subcategories = category.getSubcategories() != null 
                ? category.getSubcategories().stream()
                    .map(this::toSubcategoryResponse)
                    .collect(Collectors.toList())
                : List.of();

        return CategoryWithSubcategoriesResponse.builder()
                .categoryId(category.getId())
                .name(category.getName())
                .subcategories(subcategories)
                .build();
    }

    private SubcategoryResponse toSubcategoryResponse(Subcategory subcategory) {
        return SubcategoryResponse.builder()
                .subcategoryId(subcategory.getId())
                .name(subcategory.getName())
                .build();
    }
}
