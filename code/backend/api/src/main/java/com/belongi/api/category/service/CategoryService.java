package com.belongi.api.category.service;

import com.belongi.api.category.dto.request.CreateCategoryReqDTO;
import com.belongi.api.category.dto.request.UpdateCategoryReqDTO;
import com.belongi.api.category.dto.request.UpdateCategoryStatusReqDTO;
import com.belongi.api.category.dto.response.CategoryResponseDTO;
import com.belongi.api.category.dto.response.CategoryTreeResponseDTO;

import java.util.List;

public interface CategoryService {

    List<CategoryResponseDTO> getActiveCategories(Long parentId, boolean rootOnly);

    List<CategoryTreeResponseDTO> getActiveCategoryTree();

    CategoryResponseDTO getCategoryById(Long id, boolean includeInactive);

    List<CategoryResponseDTO> getAllCategoriesForAdmin(Boolean isActive);

    CategoryResponseDTO createCategory(CreateCategoryReqDTO request);

    CategoryResponseDTO updateCategory(Long id, UpdateCategoryReqDTO request);

    CategoryResponseDTO updateCategoryStatus(Long id, UpdateCategoryStatusReqDTO request);

    void deleteCategory(Long id);
}
