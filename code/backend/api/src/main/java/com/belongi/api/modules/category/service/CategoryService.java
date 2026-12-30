package com.belongi.api.modules.category.service;

import com.belongi.api.modules.category.dto.request.CreateCategoryReqDTO;
import com.belongi.api.modules.category.dto.request.UpdateCategoryReqDTO;
import com.belongi.api.modules.category.dto.request.UpdateCategoryStatusReqDTO;
import com.belongi.api.modules.category.dto.response.AdminCategoryPageResponseDTO;
import com.belongi.api.modules.category.dto.response.CategoryResponseDTO;
import com.belongi.api.modules.category.dto.response.CategoryTreeResponseDTO;

import java.util.List;

public interface CategoryService {

    List<CategoryResponseDTO> getActiveCategories(Long parentId, boolean rootOnly);

    List<CategoryTreeResponseDTO> getActiveCategoryTree();

    CategoryResponseDTO getCategoryById(Long id, boolean includeInactive);

    AdminCategoryPageResponseDTO getAdminCategoriesPage(
            int page,
            int size,
            Boolean isActive,
            boolean rootOnly,
            String query
    );

    CategoryResponseDTO createCategory(CreateCategoryReqDTO request);

    CategoryResponseDTO updateCategory(Long id, UpdateCategoryReqDTO request);

    CategoryResponseDTO updateCategoryStatus(Long id, UpdateCategoryStatusReqDTO request);

    void deleteCategory(Long id);
}
