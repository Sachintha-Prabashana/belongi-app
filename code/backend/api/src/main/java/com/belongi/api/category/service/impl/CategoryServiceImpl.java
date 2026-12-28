package com.belongi.api.category.service.impl;

import com.belongi.api.category.dto.request.CreateCategoryReqDTO;
import com.belongi.api.category.dto.request.UpdateCategoryReqDTO;
import com.belongi.api.category.dto.request.UpdateCategoryStatusReqDTO;
import com.belongi.api.category.dto.response.CategoryResponseDTO;
import com.belongi.api.category.dto.response.CategoryTreeResponseDTO;
import com.belongi.api.category.entity.Category;
import com.belongi.api.category.mapper.CategoryMapper;
import com.belongi.api.category.repository.CategoryRepository;
import com.belongi.api.category.service.CategoryService;
import com.belongi.api.common.exception.BadRequestException;
import com.belongi.api.common.exception.ConflictException;
import com.belongi.api.common.exception.ResourceNotFoundException;
import com.belongi.api.item.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getActiveCategories(Long parentId, boolean rootOnly) {
        List<Category> categories;
        if (parentId != null) {
            if (parentId <= 0L) {
                throw new BadRequestException("Invalid parent category ID");
            }
            categories = categoryRepository.findAllActiveByParentIdWithParent(parentId);
        } else if (rootOnly) {
            categories = categoryRepository.findAllActiveRootWithParent();
        } else {
            categories = categoryRepository.findAllActiveWithParent();
        }
        return categories.stream()
                .map(categoryMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryTreeResponseDTO> getActiveCategoryTree() {
        List<Category> activeCategories = categoryRepository.findAllActiveWithParent();

        Map<Long, List<Category>> childrenByParentId = new HashMap<>();
        List<Category> roots = new ArrayList<>();

        for (Category category : activeCategories) {
            if (category.getParent() == null) {
                roots.add(category);
            } else {
                childrenByParentId
                        .computeIfAbsent(category.getParent().getId(), k -> new ArrayList<>())
                        .add(category);
            }
        }

        return roots.stream()
                .map(root -> buildTreeNode(root, childrenByParentId))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponseDTO getCategoryById(Long id, boolean includeInactive) {
        Category category = categoryRepository.findByIdWithParent(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!includeInactive && !Boolean.TRUE.equals(category.getIsActive())) {
            throw new ResourceNotFoundException("Category not found");
        }

        return categoryMapper.toResponseDTO(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategoriesForAdmin(Boolean isActive) {
        List<Category> categories = (isActive == null)
                ? categoryRepository.findAllWithParent()
                : categoryRepository.findAllByIsActiveWithParent(isActive);

        return categories.stream()
                .map(categoryMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public CategoryResponseDTO createCategory(CreateCategoryReqDTO request) {
        String normalizedName = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new ConflictException("Category name already exists");
        }

        Category parent = resolveActiveParent(request.getParentId(), null);

        Category category = categoryMapper.toEntity(request);
        category.setName(normalizedName);
        category.setDescription(normalizeDescription(request.getDescription()));
        category.setParent(parent);

        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public CategoryResponseDTO updateCategory(Long id, UpdateCategoryReqDTO request) {
        Category category = categoryRepository.findByIdWithParent(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        String normalizedName = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, id)) {
            throw new ConflictException("Category name already exists");
        }

        if (Boolean.FALSE.equals(request.getIsActive())
                && categoryRepository.existsByParentIdAndIsActiveTrue(id)) {
            throw new BadRequestException("Cannot deactivate a category that has active subcategories");
        }

        Category parent = resolveActiveParent(request.getParentId(), id);

        category.setName(normalizedName);
        category.setDescription(normalizeDescription(request.getDescription()));
        category.setParent(parent);
        category.setIsActive(request.getIsActive());

        Category updated = categoryRepository.save(category);
        return categoryMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional
    public CategoryResponseDTO updateCategoryStatus(Long id, UpdateCategoryStatusReqDTO request) {
        Category category = categoryRepository.findByIdWithParent(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (Boolean.FALSE.equals(request.getIsActive())
                && categoryRepository.existsByParentIdAndIsActiveTrue(id)) {
            throw new BadRequestException("Cannot deactivate a category that has active subcategories");
        }

        if (Boolean.TRUE.equals(request.getIsActive())
                && category.getParent() != null
                && !Boolean.TRUE.equals(category.getParent().getIsActive())) {
            throw new BadRequestException("Cannot activate a category while its parent category is inactive");
        }

        category.setIsActive(request.getIsActive());
        Category updated = categoryRepository.save(category);
        return categoryMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (categoryRepository.existsByParentId(id)) {
            throw new ConflictException("Cannot delete a category that has subcategories. Deactivate it instead.");
        }

        if (itemRepository.existsByCategoryId(id)) {
            throw new ConflictException("Cannot delete a category linked to reported items. Deactivate it instead.");
        }

        categoryRepository.delete(category);
    }

    private Category resolveActiveParent(Long parentId, Long currentCategoryId) {
        // null means top-level parent category (stored as NULL in DB FK)
        if (parentId == null) {
            return null;
        }
        if (parentId <= 0L) {
            throw new BadRequestException("Invalid parent category ID");
        }
        if (currentCategoryId != null && parentId.equals(currentCategoryId)) {
            throw new BadRequestException("A category cannot be its own parent");
        }

        Category parent = categoryRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent category not found"));

        if (!Boolean.TRUE.equals(parent.getIsActive())) {
            throw new BadRequestException("Cannot assign an inactive parent category");
        }

        // Prevent circular hierarchy (e.g., A -> B -> A)
        if (currentCategoryId != null) {
            Category cursor = parent.getParent();
            while (cursor != null) {
                if (currentCategoryId.equals(cursor.getId())) {
                    throw new BadRequestException("Circular category hierarchy is not allowed");
                }
                cursor = cursor.getParent();
            }
        }

        return parent;
    }

    private String normalizeDescription(String description) {
        if (description == null) {
            return null;
        }
        String trimmed = description.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private CategoryTreeResponseDTO buildTreeNode(
            Category category,
            Map<Long, List<Category>> childrenByParentId
    ) {
        List<CategoryTreeResponseDTO> children = childrenByParentId
                .getOrDefault(category.getId(), List.of())
                .stream()
                .map(child -> buildTreeNode(child, childrenByParentId))
                .toList();

        return CategoryTreeResponseDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .parentId(category.getParent() != null ? category.getParent().getId() : null)
                .subcategories(children)
                .build();
    }
}
