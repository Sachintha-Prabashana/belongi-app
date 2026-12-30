package com.belongi.api.modules.category.service.impl;

import com.belongi.api.modules.category.dto.request.CreateCategoryReqDTO;
import com.belongi.api.modules.category.dto.request.UpdateCategoryReqDTO;
import com.belongi.api.modules.category.dto.request.UpdateCategoryStatusReqDTO;
import com.belongi.api.modules.category.dto.response.AdminCategoryNodeResponseDTO;
import com.belongi.api.modules.category.dto.response.AdminCategoryPageResponseDTO;
import com.belongi.api.modules.category.dto.response.CategoryResponseDTO;
import com.belongi.api.modules.category.dto.response.CategoryTreeResponseDTO;
import com.belongi.api.modules.category.entity.Category;
import com.belongi.api.modules.category.mapper.CategoryMapper;
import com.belongi.api.modules.category.repository.CategoryRepository;
import com.belongi.api.modules.category.service.CategoryService;
import com.belongi.api.common.exception.BadRequestException;
import com.belongi.api.common.exception.ConflictException;
import com.belongi.api.common.exception.ResourceNotFoundException;
import com.belongi.api.common.response.PagedResponse;
import com.belongi.api.modules.item.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private static final int MAX_PAGE_SIZE = 50;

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
    public AdminCategoryPageResponseDTO getAdminCategoriesPage(
            int page,
            int size,
            Boolean isActive,
            boolean rootOnly,
            String query
    ) {
        if (page < 0) {
            throw new BadRequestException("Page index must not be negative");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("Page size must be between 1 and " + MAX_PAGE_SIZE);
        }

        String normalizedQuery = (query == null || query.isBlank())
                ? null
                : query.trim().toLowerCase(Locale.ROOT);
        boolean hasQuery = normalizedQuery != null;
        String likePattern = hasQuery ? "%" + normalizedQuery + "%" : "%";
        boolean hasActiveFilter = isActive != null;
        boolean activeValue = Boolean.TRUE.equals(isActive);

        Page<Category> rootPage = categoryRepository.findAdminRootCategoriesPage(
                hasActiveFilter,
                activeValue,
                rootOnly,
                hasQuery,
                likePattern,
                PageRequest.of(page, size)
        );

        List<Category> roots = rootPage.getContent();
        Map<Long, List<Category>> childrenByParentId = new HashMap<>();

        if (!rootOnly && !roots.isEmpty()) {
            List<Long> rootIds = roots.stream().map(Category::getId).toList();
            for (Category child : categoryRepository.findAllByParentIdsWithParent(rootIds)) {
                childrenByParentId
                        .computeIfAbsent(child.getParent().getId(), k -> new ArrayList<>())
                        .add(child);
            }
        }

        List<AdminCategoryNodeResponseDTO> nodes = roots.stream()
                .map(root -> {
                    List<Category> allChildren = childrenByParentId.getOrDefault(root.getId(), List.of());
                    List<Category> filteredChildren = filterSubcategories(
                            root, allChildren, isActive, rootOnly, normalizedQuery
                    );
                    return AdminCategoryNodeResponseDTO.builder()
                            .category(categoryMapper.toResponseDTO(root))
                            .subcategories(filteredChildren.stream()
                                    .map(categoryMapper::toResponseDTO)
                                    .toList())
                            .build();
                })
                .toList();

        long activeCount = categoryRepository.countByIsActive(true);
        long inactiveCount = categoryRepository.countByIsActive(false);

        PagedResponse<AdminCategoryNodeResponseDTO> pagedNodes =
                PagedResponse.<AdminCategoryNodeResponseDTO>builder()
                        .content(nodes)
                        .page(rootPage.getNumber())
                        .size(rootPage.getSize())
                        .totalElements(rootPage.getTotalElements())
                        .totalPages(rootPage.getTotalPages())
                        .hasNext(rootPage.hasNext())
                        .hasPrevious(rootPage.hasPrevious())
                        .build();

        return AdminCategoryPageResponseDTO.builder()
                .page(pagedNodes)
                .totalCategories(activeCount + inactiveCount)
                .activeCategories(activeCount)
                .inactiveCategories(inactiveCount)
                .build();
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

    private List<Category> filterSubcategories(
            Category root,
            List<Category> allChildren,
            Boolean isActive,
            boolean rootOnly,
            String normalizedQuery
    ) {
        if (rootOnly || allChildren.isEmpty()) {
            return List.of();
        }
        if (isActive == null && normalizedQuery == null) {
            return allChildren;
        }
        List<Category> matching = allChildren.stream()
                .filter(child -> (isActive == null || isActive.equals(child.getIsActive()))
                        && matchesQuery(child, normalizedQuery))
                .toList();

        boolean rootMatches = (isActive == null || isActive.equals(root.getIsActive()))
                && matchesQuery(root, normalizedQuery);

        if (!matching.isEmpty()) {
            return matching;
        }
        return (rootMatches && isActive == null && normalizedQuery == null) ? allChildren : matching;
    }

    private boolean matchesQuery(Category category, String normalizedQuery) {
        if (normalizedQuery == null) {
            return true;
        }
        String name = category.getName() != null ? category.getName().toLowerCase(Locale.ROOT) : "";
        String desc = category.getDescription() != null ? category.getDescription().toLowerCase(Locale.ROOT) : "";
        return name.contains(normalizedQuery) || desc.contains(normalizedQuery);
    }

    private Category resolveActiveParent(Long parentId, Long currentCategoryId) {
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
