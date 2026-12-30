package com.belongi.api.category.service.impl;

import com.belongi.api.modules.category.dto.request.CreateCategoryReqDTO;
import com.belongi.api.modules.category.dto.request.UpdateCategoryReqDTO;
import com.belongi.api.modules.category.dto.request.UpdateCategoryStatusReqDTO;
import com.belongi.api.modules.category.dto.response.AdminCategoryPageResponseDTO;
import com.belongi.api.modules.category.dto.response.CategoryResponseDTO;
import com.belongi.api.modules.category.dto.response.CategoryTreeResponseDTO;
import com.belongi.api.modules.category.entity.Category;
import com.belongi.api.modules.category.mapper.CategoryMapper;
import com.belongi.api.modules.category.repository.CategoryRepository;
import com.belongi.api.common.exception.BadRequestException;
import com.belongi.api.common.exception.ConflictException;
import com.belongi.api.common.exception.ResourceNotFoundException;
import com.belongi.api.modules.item.repository.ItemRepository;
import com.belongi.api.modules.category.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void createCategory_topLevelWithNullParentId_savesSuccessfully() {
        CreateCategoryReqDTO request = new CreateCategoryReqDTO();
        request.setName("  Electronics  ");
        request.setDescription("  Gadgets and devices  ");
        request.setParentId(null);

        Category mappedEntity = new Category();
        mappedEntity.setIsActive(true);

        Category savedEntity = category(1L, "Electronics", "Gadgets and devices", null, true);
        CategoryResponseDTO responseDTO = CategoryResponseDTO.builder()
                .id(1L)
                .name("Electronics")
                .description("Gadgets and devices")
                .parentId(null)
                .parentName(null)
                .isActive(true)
                .build();

        when(categoryRepository.existsByNameIgnoreCase("Electronics")).thenReturn(false);
        when(categoryMapper.toEntity(request)).thenReturn(mappedEntity);
        when(categoryRepository.save(mappedEntity)).thenReturn(savedEntity);
        when(categoryMapper.toResponseDTO(savedEntity)).thenReturn(responseDTO);

        CategoryResponseDTO result = categoryService.createCategory(request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Electronics");
        assertThat(result.getParentId()).isNull();
        assertThat(mappedEntity.getName()).isEqualTo("Electronics");
        assertThat(mappedEntity.getDescription()).isEqualTo("Gadgets and devices");
        assertThat(mappedEntity.getParent()).isNull();
    }

    @Test
    void createCategory_duplicateName_throwsConflict() {
        CreateCategoryReqDTO request = new CreateCategoryReqDTO();
        request.setName("Electronics");

        when(categoryRepository.existsByNameIgnoreCase("Electronics")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.createCategory(request))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Category name already exists");

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void createCategory_inactiveParent_throwsBadRequest() {
        CreateCategoryReqDTO request = new CreateCategoryReqDTO();
        request.setName("Laptops");
        request.setParentId(2L);

        Category inactiveParent = category(2L, "Electronics", null, null, false);

        when(categoryRepository.existsByNameIgnoreCase("Laptops")).thenReturn(false);
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(inactiveParent));

        assertThatThrownBy(() -> categoryService.createCategory(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Cannot assign an inactive parent category");
    }

    @Test
    void updateCategory_selfParent_throwsBadRequest() {
        Category existing = category(5L, "Bags", null, null, true);
        UpdateCategoryReqDTO request = new UpdateCategoryReqDTO();
        request.setName("Bags");
        request.setParentId(5L);
        request.setIsActive(true);

        when(categoryRepository.findByIdWithParent(5L)).thenReturn(Optional.of(existing));
        when(categoryRepository.existsByNameIgnoreCaseAndIdNot("Bags", 5L)).thenReturn(false);

        assertThatThrownBy(() -> categoryService.updateCategory(5L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("A category cannot be its own parent");
    }

    @Test
    void updateCategory_circularHierarchy_throwsBadRequest() {
        Category root = category(1L, "Electronics", null, null, true);
        Category child = category(2L, "Audio", null, root, true);
        Category grandChild = category(3L, "Earbuds", null, child, true);

        UpdateCategoryReqDTO request = new UpdateCategoryReqDTO();
        request.setName("Electronics");
        request.setParentId(3L);
        request.setIsActive(true);

        when(categoryRepository.findByIdWithParent(1L)).thenReturn(Optional.of(root));
        when(categoryRepository.existsByNameIgnoreCaseAndIdNot("Electronics", 1L)).thenReturn(false);
        when(categoryRepository.findById(3L)).thenReturn(Optional.of(grandChild));

        assertThatThrownBy(() -> categoryService.updateCategory(1L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Circular category hierarchy is not allowed");
    }

    @Test
    void updateCategoryStatus_deactivateWithActiveChildren_throwsBadRequest() {
        Category parent = category(1L, "Electronics", null, null, true);
        UpdateCategoryStatusReqDTO request = new UpdateCategoryStatusReqDTO();
        request.setIsActive(false);

        when(categoryRepository.findByIdWithParent(1L)).thenReturn(Optional.of(parent));
        when(categoryRepository.existsByParentIdAndIsActiveTrue(1L)).thenReturn(true);

        assertThatThrownBy(() -> categoryService.updateCategoryStatus(1L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Cannot deactivate a category that has active subcategories");
    }

    @Test
    void updateCategoryStatus_activateWithInactiveParent_throwsBadRequest() {
        Category inactiveParent = category(1L, "Electronics", null, null, false);
        Category child = category(2L, "Laptops", null, inactiveParent, false);
        UpdateCategoryStatusReqDTO request = new UpdateCategoryStatusReqDTO();
        request.setIsActive(true);

        when(categoryRepository.findByIdWithParent(2L)).thenReturn(Optional.of(child));

        assertThatThrownBy(() -> categoryService.updateCategoryStatus(2L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Cannot activate a category while its parent category is inactive");
    }

    @Test
    void deleteCategory_withSubcategories_throwsConflict() {
        Category parent = category(1L, "Electronics", null, null, true);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(parent));
        when(categoryRepository.existsByParentId(1L)).thenReturn(true);

        assertThatThrownBy(() -> categoryService.deleteCategory(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("subcategories");

        verify(categoryRepository, never()).delete(any());
    }

    @Test
    void deleteCategory_withLinkedItems_throwsConflict() {
        Category leaf = category(2L, "Keys", null, null, true);

        when(categoryRepository.findById(2L)).thenReturn(Optional.of(leaf));
        when(categoryRepository.existsByParentId(2L)).thenReturn(false);
        when(itemRepository.existsByCategoryId(2L)).thenReturn(true);

        assertThatThrownBy(() -> categoryService.deleteCategory(2L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("reported items");

        verify(categoryRepository, never()).delete(any());
    }

    @Test
    void deleteCategory_unused_deletesSuccessfully() {
        Category leaf = category(2L, "Keys", null, null, true);

        when(categoryRepository.findById(2L)).thenReturn(Optional.of(leaf));
        when(categoryRepository.existsByParentId(2L)).thenReturn(false);
        when(itemRepository.existsByCategoryId(2L)).thenReturn(false);

        categoryService.deleteCategory(2L);

        verify(categoryRepository).delete(leaf);
    }

    @Test
    void getCategoryById_inactiveCategory_hiddenForUserVisibleForAdmin() {
        Category inactive = category(4L, "Archived", null, null, false);
        CategoryResponseDTO dto = CategoryResponseDTO.builder()
                .id(4L)
                .name("Archived")
                .isActive(false)
                .build();

        when(categoryRepository.findByIdWithParent(4L)).thenReturn(Optional.of(inactive));
        when(categoryMapper.toResponseDTO(inactive)).thenReturn(dto);

        assertThatThrownBy(() -> categoryService.getCategoryById(4L, false))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Category not found");

        CategoryResponseDTO adminResult = categoryService.getCategoryById(4L, true);
        assertThat(adminResult.getId()).isEqualTo(4L);
        assertThat(adminResult.getIsActive()).isFalse();
    }

    @Test
    void getActiveCategoryTree_buildsNestedHierarchy() {
        Category root = category(1L, "Electronics", "Devices", null, true);
        Category child = category(2L, "Phones", "Mobile devices", root, true);
        Category otherRoot = category(3L, "Keys", "House & car keys", null, true);

        when(categoryRepository.findAllActiveWithParent()).thenReturn(List.of(root, child, otherRoot));

        List<CategoryTreeResponseDTO> tree = categoryService.getActiveCategoryTree();

        assertThat(tree).hasSize(2);
        CategoryTreeResponseDTO electronicsNode = tree.get(0);
        assertThat(electronicsNode.getId()).isEqualTo(1L);
        assertThat(electronicsNode.getParentId()).isNull();
        assertThat(electronicsNode.getSubcategories()).hasSize(1);
        assertThat(electronicsNode.getSubcategories().get(0).getId()).isEqualTo(2L);
        assertThat(electronicsNode.getSubcategories().get(0).getParentId()).isEqualTo(1L);
        assertThat(tree.get(1).getSubcategories()).isEmpty();
    }

    @Test
    void getActiveCategories_rootOnlyTrue_queriesRootCategories() {
        Category root = category(1L, "Keys", null, null, true);
        CategoryResponseDTO dto = CategoryResponseDTO.builder().id(1L).name("Keys").parentId(null).build();

        when(categoryRepository.findAllActiveRootWithParent()).thenReturn(List.of(root));
        when(categoryMapper.toResponseDTO(root)).thenReturn(dto);

        List<CategoryResponseDTO> result = categoryService.getActiveCategories(null, true);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getParentId()).isNull();
        verify(categoryRepository).findAllActiveRootWithParent();
    }

    @Test
    void getAdminCategoriesPage_paginates10RootNodesAttachesSubcategoriesAndReturnsGlobalCounts() {
        Category wallets = category(1L, "Wallets", "Leather goods", null, true);
        Category bifold = category(11L, "Bifold Wallets", "Foldable", wallets, true);
        Category archivedChild = category(12L, "Old Pouch", "Retired", wallets, false);

        CategoryResponseDTO walletsDto = CategoryResponseDTO.builder().id(1L).name("Wallets").isActive(true).build();
        CategoryResponseDTO bifoldDto = CategoryResponseDTO.builder().id(11L).name("Bifold Wallets").parentId(1L).isActive(true).build();
        CategoryResponseDTO archivedDto = CategoryResponseDTO.builder().id(12L).name("Old Pouch").parentId(1L).isActive(false).build();

        when(categoryRepository.findAdminRootCategoriesPage(
                eq(false), eq(false), eq(false), eq(false), eq("%"), eq(PageRequest.of(0, 10))
        )).thenReturn(new PageImpl<>(List.of(wallets), PageRequest.of(0, 10), 11));
        when(categoryRepository.findAllByParentIdsWithParent(List.of(1L)))
                .thenReturn(List.of(bifold, archivedChild));
        when(categoryMapper.toResponseDTO(wallets)).thenReturn(walletsDto);
        when(categoryMapper.toResponseDTO(bifold)).thenReturn(bifoldDto);
        when(categoryMapper.toResponseDTO(archivedChild)).thenReturn(archivedDto);
        when(categoryRepository.countByIsActive(true)).thenReturn(12L);
        when(categoryRepository.countByIsActive(false)).thenReturn(1L);

        AdminCategoryPageResponseDTO response = categoryService.getAdminCategoriesPage(0, 10, null, false, null);

        assertThat(response.getTotalCategories()).isEqualTo(13L);
        assertThat(response.getActiveCategories()).isEqualTo(12L);
        assertThat(response.getInactiveCategories()).isEqualTo(1L);
        assertThat(response.getPage().getPage()).isZero();
        assertThat(response.getPage().getSize()).isEqualTo(10);
        assertThat(response.getPage().getTotalElements()).isEqualTo(11L);
        assertThat(response.getPage().getTotalPages()).isEqualTo(2);
        assertThat(response.getPage().isHasNext()).isTrue();
        assertThat(response.getPage().getContent()).hasSize(1);
        assertThat(response.getPage().getContent().get(0).getSubcategories()).hasSize(2);
    }

    @Test
    void getAdminCategoriesPage_invalidPageOrSize_throwsBadRequest() {
        assertThatThrownBy(() -> categoryService.getAdminCategoriesPage(-1, 10, null, false, null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Page index");

        assertThatThrownBy(() -> categoryService.getAdminCategoriesPage(0, 0, null, false, null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Page size");

        assertThatThrownBy(() -> categoryService.getAdminCategoriesPage(0, 51, null, false, null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Page size");
    }

    private Category category(Long id, String name, String description, Category parent, boolean isActive) {
        Category category = new Category();
        category.setId(id);
        category.setName(name);
        category.setDescription(description);
        category.setParent(parent);
        category.setIsActive(isActive);
        return category;
    }
}
