package com.sona.trackwise.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubcategoryRequest {
    @NotBlank(message = "Subcategory name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Category ID is required")
    private Integer categoryId;
}
