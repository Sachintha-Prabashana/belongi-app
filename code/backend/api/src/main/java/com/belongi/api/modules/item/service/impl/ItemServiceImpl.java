package com.belongi.api.modules.item.service.impl;

import com.belongi.api.modules.category.entity.Category;
import com.belongi.api.modules.category.repository.CategoryRepository;
import com.belongi.api.common.exception.BadRequestException;
import com.belongi.api.common.exception.ForbiddenException;
import com.belongi.api.common.exception.ResourceNotFoundException;
import com.belongi.api.common.response.PagedResponse;
import com.belongi.api.modules.item.dto.request.CreateItemReqDTO;
import com.belongi.api.modules.item.dto.request.ModerateItemStatusReqDTO;
import com.belongi.api.modules.item.dto.request.UpdateItemReqDTO;
import com.belongi.api.modules.item.dto.request.UpdateItemStatusReqDTO;
import com.belongi.api.modules.item.dto.response.ItemDetailResponseDTO;
import com.belongi.api.modules.item.dto.response.ItemImageResponseDTO;
import com.belongi.api.modules.item.dto.response.ItemStatsResponseDTO;
import com.belongi.api.modules.item.dto.response.ItemSummaryResponseDTO;
import com.belongi.api.modules.item.dto.response.MyItemsPageResponseDTO;
import com.belongi.api.modules.item.entity.Item;
import com.belongi.api.modules.item.entity.ItemImage;
import com.belongi.api.modules.item.entity.ItemStatus;
import com.belongi.api.modules.item.entity.ItemType;
import com.belongi.api.modules.item.mapper.ItemMapper;
import com.belongi.api.modules.item.repository.ItemImageRepository;
import com.belongi.api.modules.item.repository.ItemRepository;
import com.belongi.api.modules.item.repository.ItemSpecifications;
import com.belongi.api.modules.item.service.ItemService;
import com.belongi.api.modules.media.config.R2StorageProperties;
import com.belongi.api.modules.media.model.MediaFolder;
import com.belongi.api.modules.media.model.UploadedMedia;
import com.belongi.api.modules.media.service.MediaStorageService;
import com.belongi.api.modules.user.entity.User;
import com.belongi.api.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private static final int MAX_PAGE_SIZE = 50;

    private final ItemRepository itemRepository;
    private final ItemImageRepository itemImageRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ItemMapper itemMapper;
    private final MediaStorageService mediaStorageService;
    private final R2StorageProperties r2StorageProperties;

    @Override
    @Transactional
    public ItemDetailResponseDTO createItem(Long currentUserId, CreateItemReqDTO request) {
        User reporter = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Category category = findActiveCategoryOrThrow(request.getCategoryId());

        Item item = itemMapper.toEntity(request);
        item.setUser(reporter);
        item.setCategory(category);
        item.setTitle(request.getTitle().trim());
        item.setDescription(request.getDescription().trim());
        item.setLocationName(request.getLocationName().trim());
        item.setCity(request.getCity().trim());
        item.setContactPhone(trimToNull(request.getContactPhone()));
        item.setStatus(ItemStatus.OPEN);

        Item saved = itemRepository.save(item);
        return itemMapper.toDetailDTO(saved, Collections.emptyList(), true);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ItemSummaryResponseDTO> getItemsFeed(
            int page,
            int size,
            ItemType type,
            Long categoryId,
            String city,
            String query
    ) {
        Pageable pageable = buildPageable(page, size);
        List<Long> categoryIds = resolveCategoryFilterIds(categoryId);

        Specification<Item> spec = ItemSpecifications.withFilters(
                null,
                type,
                ItemStatus.OPEN,
                null,
                categoryIds,
                city,
                query
        );

        Page<Item> itemPage = itemRepository.findAll(spec, pageable);
        return toPagedSummaryResponse(itemPage);
    }

    @Override
    @Transactional(readOnly = true)
    public ItemStatsResponseDTO getItemsSummary() {
        long openFound = itemRepository.countByItemTypeAndStatus(ItemType.FOUND, ItemStatus.OPEN);
        long openLost = itemRepository.countByItemTypeAndStatus(ItemType.LOST, ItemStatus.OPEN);
        long resolved = itemRepository.countByStatus(ItemStatus.RESOLVED);

        return ItemStatsResponseDTO.builder()
                .openFoundCount(openFound)
                .openLostCount(openLost)
                .resolvedCount(resolved)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public MyItemsPageResponseDTO getMyItems(
            Long currentUserId,
            int page,
            int size,
            ItemType type,
            ItemStatus status
    ) {
        Pageable pageable = buildPageable(page, size);

        Specification<Item> spec = ItemSpecifications.withFilters(
                currentUserId,
                type,
                status,
                ItemStatus.REMOVED,
                null,
                null,
                null
        );

        Page<Item> itemPage = itemRepository.findAll(spec, pageable);

        return MyItemsPageResponseDTO.builder()
                .page(toPagedSummaryResponse(itemPage))
                .totalCount(itemRepository.countByUserIdAndStatusNot(currentUserId, ItemStatus.REMOVED))
                .openCount(itemRepository.countByUserIdAndStatus(currentUserId, ItemStatus.OPEN))
                .resolvedCount(itemRepository.countByUserIdAndStatus(currentUserId, ItemStatus.RESOLVED))
                .closedCount(itemRepository.countByUserIdAndStatus(currentUserId, ItemStatus.CLOSED))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ItemDetailResponseDTO getItemById(Long id, Long currentUserId, boolean isAdmin) {
        Item item = itemRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        if (item.getStatus() == ItemStatus.REMOVED && !isAdmin) {
            throw new ResourceNotFoundException("Item not found");
        }

        List<ItemImageResponseDTO> images = loadItemImages(id);
        boolean isOwner = currentUserId != null && item.getUser().getId().equals(currentUserId);
        return itemMapper.toDetailDTO(item, images, isOwner);
    }

    @Override
    @Transactional
    public ItemDetailResponseDTO updateItem(Long id, Long currentUserId, UpdateItemReqDTO request) {
        Item item = findNonRemovedItemOrThrow(id);
        assertOwner(item, currentUserId, "You do not have permission to edit this item");

        if (item.getStatus() == ItemStatus.RESOLVED) {
            throw new BadRequestException("Resolved items cannot be edited");
        }

        if (!item.getCategory().getId().equals(request.getCategoryId())) {
            Category newCategory = findActiveCategoryOrThrow(request.getCategoryId());
            item.setCategory(newCategory);
        }

        item.setTitle(request.getTitle().trim());
        item.setDescription(request.getDescription().trim());
        item.setLocationName(request.getLocationName().trim());
        item.setCity(request.getCity().trim());
        item.setLatitude(request.getLatitude());
        item.setLongitude(request.getLongitude());
        item.setEventDate(request.getEventDate());
        item.setContactPhone(trimToNull(request.getContactPhone()));

        Item saved = itemRepository.save(item);
        return itemMapper.toDetailDTO(saved, loadItemImages(saved.getId()), true);
    }

    @Override
    @Transactional
    public ItemDetailResponseDTO updateItemStatus(Long id, Long currentUserId, UpdateItemStatusReqDTO request) {
        Item item = findNonRemovedItemOrThrow(id);
        assertOwner(item, currentUserId, "You do not have permission to update this item status");

        if (item.getStatus() == ItemStatus.RESOLVED) {
            throw new BadRequestException("Resolved items cannot be changed by the owner");
        }

        ItemStatus targetStatus = request.getStatus();
        if (targetStatus != ItemStatus.OPEN && targetStatus != ItemStatus.CLOSED) {
            throw new BadRequestException("Owners can only set item status to OPEN or CLOSED");
        }

        item.setStatus(targetStatus);
        Item saved = itemRepository.save(item);
        return itemMapper.toDetailDTO(saved, loadItemImages(saved.getId()), true);
    }

    @Override
    @Transactional
    public void deleteItem(Long id, Long currentUserId, boolean isAdmin) {
        Item item = itemRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        boolean isOwner = currentUserId != null && item.getUser().getId().equals(currentUserId);
        if (!isOwner && !isAdmin) {
            throw new ForbiddenException("You do not have permission to delete this item");
        }

        item.setStatus(ItemStatus.REMOVED);
        itemRepository.save(item);
    }

    @Override
    @Transactional
    public List<ItemImageResponseDTO> uploadItemImages(
            Long itemId,
            Long currentUserId,
            List<MultipartFile> files
    ) {
        if (files == null || files.isEmpty()) {
            throw new BadRequestException("At least one image file is required");
        }

        Item item = findNonRemovedItemOrThrow(itemId);
        assertOwner(item, currentUserId, "You do not have permission to upload images for this item");

        int existingCount = (int) itemImageRepository.countByItemId(itemId);
        int maxImages = r2StorageProperties.getMaxItemImages();
        int remainingSlots = maxImages - existingCount;

        if (remainingSlots <= 0) {
            throw new BadRequestException("Maximum of " + maxImages + " images allowed per item");
        }
        if (files.size() > remainingSlots) {
            throw new BadRequestException(
                    "You can only upload " + remainingSlots + " more image(s) for this item (max " + maxImages + ")"
            );
        }

        List<UploadedMedia> uploadedMediaList =
                mediaStorageService.uploadImages(files, MediaFolder.ITEMS, remainingSlots);

        List<String> uploadedKeys = uploadedMediaList.stream()
                .map(UploadedMedia::getStorageKey)
                .filter(StringUtils::hasText)
                .toList();

        List<ItemImage> imagesToSave = new ArrayList<>(uploadedMediaList.size());
        for (int i = 0; i < uploadedMediaList.size(); i++) {
            UploadedMedia uploaded = uploadedMediaList.get(i);
            ItemImage image = new ItemImage();
            image.setItem(item);
            image.setImageUrl(uploaded.getUrl());
            image.setStorageKey(uploaded.getStorageKey());
            image.setDisplayOrder(existingCount + i);
            imagesToSave.add(image);
        }

        try {
            List<ItemImage> savedImages = itemImageRepository.saveAll(imagesToSave);
            return savedImages.stream()
                    .map(itemMapper::toImageResponseDTO)
                    .toList();
        } catch (RuntimeException ex) {
            log.error("Failed to save item images in DB for itemId={}, rolling back {} R2 object(s)",
                    itemId, uploadedKeys.size(), ex);
            mediaStorageService.deleteMediaBatch(uploadedKeys);
            throw ex;
        }
    }

    @Override
    @Transactional
    public void deleteItemImage(Long itemId, Long imageId, Long currentUserId, boolean isAdmin) {
        Item item = itemRepository.findByIdWithDetails(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        boolean isOwner = currentUserId != null && item.getUser().getId().equals(currentUserId);
        if (!isOwner && !isAdmin) {
            throw new ForbiddenException("You do not have permission to delete images for this item");
        }

        ItemImage image = itemImageRepository.findByIdAndItemId(imageId, itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item image not found"));

        String storageKey = image.getStorageKey();
        itemImageRepository.delete(image);

        if (StringUtils.hasText(storageKey)) {
            mediaStorageService.deleteMedia(storageKey);
        }

        compactDisplayOrder(itemId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ItemSummaryResponseDTO> getAdminItemsPage(
            int page,
            int size,
            ItemType type,
            ItemStatus status,
            String query
    ) {
        Pageable pageable = buildPageable(page, size);

        Specification<Item> spec = ItemSpecifications.withFilters(
                null,
                type,
                status,
                null,
                null,
                null,
                query
        );

        Page<Item> itemPage = itemRepository.findAll(spec, pageable);
        return toPagedSummaryResponse(itemPage);
    }

    @Override
    @Transactional
    public ItemDetailResponseDTO moderateItemStatus(Long id, ModerateItemStatusReqDTO request) {
        Item item = itemRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        ItemStatus targetStatus = request.getStatus();
        if (targetStatus != ItemStatus.OPEN
                && targetStatus != ItemStatus.CLOSED
                && targetStatus != ItemStatus.REMOVED) {
            throw new BadRequestException("Admins can only moderate item status to OPEN, CLOSED, or REMOVED");
        }

        item.setStatus(targetStatus);
        Item saved = itemRepository.save(item);
        return itemMapper.toDetailDTO(saved, loadItemImages(saved.getId()), false);
    }

    private Category findActiveCategoryOrThrow(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        if (!Boolean.TRUE.equals(category.getIsActive())) {
            throw new BadRequestException("Selected category is inactive");
        }
        return category;
    }

    private Item findNonRemovedItemOrThrow(Long itemId) {
        Item item = itemRepository.findByIdWithDetails(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));
        if (item.getStatus() == ItemStatus.REMOVED) {
            throw new ResourceNotFoundException("Item not found");
        }
        return item;
    }

    private void assertOwner(Item item, Long currentUserId, String message) {
        if (currentUserId == null || !item.getUser().getId().equals(currentUserId)) {
            throw new ForbiddenException(message);
        }
    }

    private Pageable buildPageable(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private List<Long> resolveCategoryFilterIds(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        List<Long> ids = new ArrayList<>();
        ids.add(categoryId);
        List<Long> childIds = categoryRepository.findIdsByParentId(categoryId);
        if (childIds != null && !childIds.isEmpty()) {
            ids.addAll(childIds);
        }
        return ids;
    }

    private PagedResponse<ItemSummaryResponseDTO> toPagedSummaryResponse(Page<Item> itemPage) {
        List<Item> items = itemPage.getContent();
        if (items.isEmpty()) {
            return PagedResponse.<ItemSummaryResponseDTO>builder()
                    .content(Collections.emptyList())
                    .page(itemPage.getNumber())
                    .size(itemPage.getSize())
                    .totalElements(itemPage.getTotalElements())
                    .totalPages(itemPage.getTotalPages())
                    .hasNext(itemPage.hasNext())
                    .hasPrevious(itemPage.hasPrevious())
                    .build();
        }

        List<Long> itemIds = items.stream().map(Item::getId).toList();
        List<ItemImage> images = itemImageRepository.findByItemIdInOrderByItemIdAscDisplayOrderAsc(itemIds);

        Map<Long, List<ItemImage>> imagesByItemId = images.stream()
                .collect(Collectors.groupingBy(
                        img -> img.getItem().getId(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<ItemSummaryResponseDTO> content = items.stream()
                .map(item -> {
                    List<ItemImage> itemImages = imagesByItemId.getOrDefault(item.getId(), Collections.emptyList());
                    String thumbnailUrl = itemImages.isEmpty() ? null : itemImages.get(0).getImageUrl();
                    return itemMapper.toSummaryDTO(item, thumbnailUrl, itemImages.size());
                })
                .toList();

        return PagedResponse.<ItemSummaryResponseDTO>builder()
                .content(content)
                .page(itemPage.getNumber())
                .size(itemPage.getSize())
                .totalElements(itemPage.getTotalElements())
                .totalPages(itemPage.getTotalPages())
                .hasNext(itemPage.hasNext())
                .hasPrevious(itemPage.hasPrevious())
                .build();
    }

    private List<ItemImageResponseDTO> loadItemImages(Long itemId) {
        return itemImageRepository.findByItemIdOrderByDisplayOrderAsc(itemId).stream()
                .map(itemMapper::toImageResponseDTO)
                .toList();
    }

    private void compactDisplayOrder(Long itemId) {
        List<ItemImage> remaining = itemImageRepository.findByItemIdOrderByDisplayOrderAsc(itemId);
        List<ItemImage> updated = new ArrayList<>();
        for (int i = 0; i < remaining.size(); i++) {
            ItemImage img = remaining.get(i);
            if (img.getDisplayOrder() == null || img.getDisplayOrder() != i) {
                img.setDisplayOrder(i);
                updated.add(img);
            }
        }
        if (!updated.isEmpty()) {
            itemImageRepository.saveAll(updated);
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
