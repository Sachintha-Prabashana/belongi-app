package com.belongi.api.category.controller;

import com.belongi.api.category.dto.request.CreateCategoryReqDTO;
import com.belongi.api.category.dto.request.UpdateCategoryReqDTO;
import com.belongi.api.category.dto.request.UpdateCategoryStatusReqDTO;
import com.belongi.api.category.dto.response.AdminCategoryPageResponseDTO;
import com.belongi.api.category.dto.response.CategoryResponseDTO;
import com.belongi.api.category.dto.response.CategoryTreeResponseDTO;
import com.belongi.api.category.service.CategoryService;
import com.belongi.api.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponseDTO>>> getActiveCategories(
            @RequestParam(required = false) Long parentId,
            @RequestParam(defaultValue = "false") boolean rootOnly
    ) {
        List<CategoryResponseDTO> result = categoryService.getActiveCategories(parentId, rootOnly);
        return ResponseEntity.ok(ApiResponse.<List<CategoryResponseDTO>>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/tree")
    public ResponseEntity<ApiResponse<List<CategoryTreeResponseDTO>>> getActiveCategoryTree() {
        List<CategoryTreeResponseDTO> result = categoryService.getActiveCategoryTree();
        return ResponseEntity.ok(ApiResponse.<List<CategoryTreeResponseDTO>>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AdminCategoryPageResponseDTO>> getAdminCategoriesPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "false") boolean rootOnly,
            @RequestParam(required = false) String q
    ) {
        AdminCategoryPageResponseDTO result =
                categoryService.getAdminCategoriesPage(page, size, active, rootOnly, q);
        return ResponseEntity.ok(ApiResponse.<AdminCategoryPageResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> getCategoryById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));

        CategoryResponseDTO result = categoryService.getCategoryById(id, isAdmin);
        return ResponseEntity.ok(ApiResponse.<CategoryResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> createCategory(
            @Valid @RequestBody CreateCategoryReqDTO request
    ) {
        CategoryResponseDTO result = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<CategoryResponseDTO>builder()
                        .success(true)
                        .data(result)
                        .timestamp(Instant.now())
                        .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCategoryReqDTO request
    ) {
        CategoryResponseDTO result = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(ApiResponse.<CategoryResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> updateCategoryStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCategoryStatusReqDTO request
    ) {
        CategoryResponseDTO result = categoryService.updateCategoryStatus(id, request);
        return ResponseEntity.ok(ApiResponse.<CategoryResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.<Map<String, String>>builder()
                .success(true)
                .data(Map.of("message", "Category deleted successfully"))
                .timestamp(Instant.now())
                .build());
    }
}
