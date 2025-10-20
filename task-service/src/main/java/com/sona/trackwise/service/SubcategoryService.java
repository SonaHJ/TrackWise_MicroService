package com.sona.trackwise.service;

import com.sona.trackwise.dto.SubcategoryRequest;
import com.sona.trackwise.dto.SubcategoryResponse;
import com.sona.trackwise.entity.Category;
import com.sona.trackwise.entity.Subcategory;
import com.sona.trackwise.repository.CategoryRepository;
import com.sona.trackwise.repository.SubcategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubcategoryService {

    private final SubcategoryRepository subcategoryRepository;
    private final CategoryRepository categoryRepository;

    public List<SubcategoryResponse> getAllSubcategories() {
        return subcategoryRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<SubcategoryResponse> getSubcategoriesByCategoryId(Integer categoryId) {
        return subcategoryRepository.findByCategoryId(categoryId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public SubcategoryResponse getSubcategoryById(Integer id) {
        return subcategoryRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Subcategory not found with id: " + id));
    }

    @Transactional
    public SubcategoryResponse createSubcategory(SubcategoryRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + request.getCategoryId()));
        
        Subcategory subcategory = new Subcategory();
        subcategory.setName(request.getName());
        subcategory.setDescription(request.getDescription());
        subcategory.setCategory(category);
        
        return toResponse(subcategoryRepository.save(subcategory));
    }

    @Transactional
    public SubcategoryResponse updateSubcategory(Integer id, SubcategoryRequest request) {
        return subcategoryRepository.findById(id)
                .map(subcategory -> {
                    if (request.getCategoryId() != null) {
                        Category category = categoryRepository.findById(request.getCategoryId())
                                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + request.getCategoryId()));
                        subcategory.setCategory(category);
                    }
                    subcategory.setName(request.getName());
                    subcategory.setDescription(request.getDescription());
                    return toResponse(subcategoryRepository.save(subcategory));
                })
                .orElseThrow(() -> new EntityNotFoundException("Subcategory not found with id: " + id));
    }

    @Transactional
    public void deleteSubcategory(Integer id) {
        if (!subcategoryRepository.existsById(id)) {
            throw new EntityNotFoundException("Subcategory not found with id: " + id);
        }
        subcategoryRepository.deleteById(id);
    }

    private SubcategoryResponse toResponse(Subcategory subcategory) {
        return SubcategoryResponse.builder()
                .subcategoryId(subcategory.getId())
                .name(subcategory.getName())
                .build();
    }
}
