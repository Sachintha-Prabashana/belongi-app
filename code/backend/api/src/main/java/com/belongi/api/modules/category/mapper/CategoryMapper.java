package com.belongi.api.modules.category.mapper;

import com.belongi.api.modules.category.dto.request.CreateCategoryReqDTO;
import com.belongi.api.modules.category.dto.response.CategoryResponseDTO;
import com.belongi.api.modules.category.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Category toEntity(CreateCategoryReqDTO request);

    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "parentName", source = "parent.name")
    CategoryResponseDTO toResponseDTO(Category category);
}
