package com.belongi.api.modules.category.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class CategoryResponseDTO {
    private Long id;
    private String name;
    private String description;
    private Long parentId;
    private String parentName;
    private Boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;
}
