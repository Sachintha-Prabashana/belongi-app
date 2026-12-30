package com.belongi.api.modules.category.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class AdminCategoryNodeResponseDTO {
    private CategoryResponseDTO category;
    private List<CategoryResponseDTO> subcategories;
}
