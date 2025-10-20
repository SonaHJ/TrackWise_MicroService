package com.sona.trackwise.controller;

import com.sona.trackwise.dto.SubcategoryRequest;
import com.sona.trackwise.dto.SubcategoryResponse;
import com.sona.trackwise.service.SubcategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subcategories")
@RequiredArgsConstructor
@Tag(name = "Subcategory Management", description = "APIs for managing subcategories")
public class SubcategoryController {

    private final SubcategoryService subcategoryService;

    @GetMapping
    @Operation(summary = "Get all subcategories")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved all subcategories")
    public ResponseEntity<List<SubcategoryResponse>> getAllSubcategories() {
        return ResponseEntity.ok(subcategoryService.getAllSubcategories());
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get subcategories by category ID")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved subcategories")
    public ResponseEntity<List<SubcategoryResponse>> getSubcategoriesByCategoryId(@PathVariable Integer categoryId) {
        return ResponseEntity.ok(subcategoryService.getSubcategoriesByCategoryId(categoryId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get subcategory by ID")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the subcategory")
    @ApiResponse(responseCode = "404", description = "Subcategory not found")
    public ResponseEntity<SubcategoryResponse> getSubcategoryById(@PathVariable Integer id) {
        return ResponseEntity.ok(subcategoryService.getSubcategoryById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new subcategory")
    @ApiResponse(responseCode = "201", description = "Subcategory created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    public SubcategoryResponse createSubcategory(@Valid @RequestBody SubcategoryRequest request) {
        return subcategoryService.createSubcategory(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing subcategory")
    @ApiResponse(responseCode = "200", description = "Subcategory updated successfully")
    @ApiResponse(responseCode = "404", description = "Subcategory not found")
    public SubcategoryResponse updateSubcategory(
            @PathVariable Integer id,
            @Valid @RequestBody SubcategoryRequest request) {
        return subcategoryService.updateSubcategory(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a subcategory")
    @ApiResponse(responseCode = "204", description = "Subcategory deleted successfully")
    @ApiResponse(responseCode = "404", description = "Subcategory not found")
    public void deleteSubcategory(@PathVariable Integer id) {
        subcategoryService.deleteSubcategory(id);
    }
}
