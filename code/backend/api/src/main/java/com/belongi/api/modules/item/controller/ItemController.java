package com.belongi.api.modules.item.controller;

import com.belongi.api.common.response.ApiResponse;
import com.belongi.api.common.response.PagedResponse;
import com.belongi.api.common.security.AuthenticatedUser;
import com.belongi.api.common.security.CurrentUser;
import com.belongi.api.modules.item.dto.request.CreateItemReqDTO;
import com.belongi.api.modules.item.dto.request.ModerateItemStatusReqDTO;
import com.belongi.api.modules.item.dto.request.UpdateItemReqDTO;
import com.belongi.api.modules.item.dto.request.UpdateItemStatusReqDTO;
import com.belongi.api.modules.item.dto.response.ItemDetailResponseDTO;
import com.belongi.api.modules.item.dto.response.ItemImageResponseDTO;
import com.belongi.api.modules.item.dto.response.ItemStatsResponseDTO;
import com.belongi.api.modules.item.dto.response.ItemSummaryResponseDTO;
import com.belongi.api.modules.item.dto.response.MyItemsPageResponseDTO;
import com.belongi.api.modules.item.entity.ItemStatus;
import com.belongi.api.modules.item.entity.ItemType;
import com.belongi.api.modules.item.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<ItemDetailResponseDTO>> createItem(
            @CurrentUser AuthenticatedUser currentUser,
            @Valid @RequestBody CreateItemReqDTO request
    ) {
        ItemDetailResponseDTO result = itemService.createItem(currentUser.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<ItemDetailResponseDTO>builder()
                        .success(true)
                        .data(result)
                        .timestamp(Instant.now())
                        .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ItemSummaryResponseDTO>>> getItemsFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) ItemType type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String q
    ) {
        PagedResponse<ItemSummaryResponseDTO> result =
                itemService.getItemsFeed(page, size, type, categoryId, city, q);
        return ResponseEntity.ok(ApiResponse.<PagedResponse<ItemSummaryResponseDTO>>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<ItemStatsResponseDTO>> getItemsSummary() {
        ItemStatsResponseDTO result = itemService.getItemsSummary();
        return ResponseEntity.ok(ApiResponse.<ItemStatsResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<MyItemsPageResponseDTO>> getMyItems(
            @CurrentUser AuthenticatedUser currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) ItemType type,
            @RequestParam(required = false) ItemStatus status
    ) {
        MyItemsPageResponseDTO result = itemService.getMyItems(currentUser.id(), page, size, type, status);
        return ResponseEntity.ok(ApiResponse.<MyItemsPageResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PagedResponse<ItemSummaryResponseDTO>>> getAdminItemsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) ItemType type,
            @RequestParam(required = false) ItemStatus status,
            @RequestParam(required = false) String q
    ) {
        PagedResponse<ItemSummaryResponseDTO> result =
                itemService.getAdminItemsPage(page, size, type, status, q);
        return ResponseEntity.ok(ApiResponse.<PagedResponse<ItemSummaryResponseDTO>>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ItemDetailResponseDTO>> getItemById(
            @PathVariable Long id,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        ItemDetailResponseDTO result = itemService.getItemById(id, currentUser.id(), currentUser.isAdmin());
        return ResponseEntity.ok(ApiResponse.<ItemDetailResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ItemDetailResponseDTO>> updateItem(
            @PathVariable Long id,
            @CurrentUser AuthenticatedUser currentUser,
            @Valid @RequestBody UpdateItemReqDTO request
    ) {
        ItemDetailResponseDTO result = itemService.updateItem(id, currentUser.id(), request);
        return ResponseEntity.ok(ApiResponse.<ItemDetailResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ItemDetailResponseDTO>> updateItemStatus(
            @PathVariable Long id,
            @CurrentUser AuthenticatedUser currentUser,
            @Valid @RequestBody UpdateItemStatusReqDTO request
    ) {
        ItemDetailResponseDTO result = itemService.updateItemStatus(id, currentUser.id(), request);
        return ResponseEntity.ok(ApiResponse.<ItemDetailResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @PatchMapping("/{id}/moderate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ItemDetailResponseDTO>> moderateItemStatus(
            @PathVariable Long id,
            @Valid @RequestBody ModerateItemStatusReqDTO request
    ) {
        ItemDetailResponseDTO result = itemService.moderateItemStatus(id, request);
        return ResponseEntity.ok(ApiResponse.<ItemDetailResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteItem(
            @PathVariable Long id,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        itemService.deleteItem(id, currentUser.id(), currentUser.isAdmin());
        return ResponseEntity.ok(ApiResponse.<Map<String, String>>builder()
                .success(true)
                .data(Map.of("message", "Item deleted successfully"))
                .timestamp(Instant.now())
                .build());
    }

    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<List<ItemImageResponseDTO>>> uploadItemImages(
            @PathVariable Long id,
            @CurrentUser AuthenticatedUser currentUser,
            @RequestPart("files") List<MultipartFile> files
    ) {
        List<ItemImageResponseDTO> result = itemService.uploadItemImages(id, currentUser.id(), files);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<List<ItemImageResponseDTO>>builder()
                        .success(true)
                        .data(result)
                        .timestamp(Instant.now())
                        .build());
    }

    @DeleteMapping("/{id}/images/{imageId}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteItemImage(
            @PathVariable Long id,
            @PathVariable Long imageId,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        itemService.deleteItemImage(id, imageId, currentUser.id(), currentUser.isAdmin());
        return ResponseEntity.ok(ApiResponse.<Map<String, String>>builder()
                .success(true)
                .data(Map.of("message", "Item image deleted successfully"))
                .timestamp(Instant.now())
                .build());
    }
}
