package com.belongi.api.modules.category.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class CategoryTreeResponseDTO {
    private Long id;
    private String name;
    private String description;
    private Long parentId;
    private List<CategoryTreeResponseDTO> subcategories;
}
