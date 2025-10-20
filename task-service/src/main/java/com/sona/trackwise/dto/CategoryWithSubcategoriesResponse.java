package com.sona.trackwise.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryWithSubcategoriesResponse {
    private Integer categoryId;
    private String name;
    private List<SubcategoryResponse> subcategories;
}
