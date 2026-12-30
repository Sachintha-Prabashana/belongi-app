package com.belongi.api.item.service.impl;

import com.belongi.api.modules.category.entity.Category;
import com.belongi.api.modules.category.repository.CategoryRepository;
import com.belongi.api.common.exception.BadRequestException;
import com.belongi.api.common.exception.ForbiddenException;
import com.belongi.api.common.exception.ResourceNotFoundException;
import com.belongi.api.common.response.PagedResponse;
import com.belongi.api.modules.item.dto.request.CreateItemReqDTO;
import com.belongi.api.modules.item.dto.request.UpdateItemStatusReqDTO;
import com.belongi.api.modules.item.dto.response.ItemDetailResponseDTO;
import com.belongi.api.modules.item.dto.response.ItemSummaryResponseDTO;
import com.belongi.api.modules.item.entity.Item;
import com.belongi.api.modules.item.entity.ItemImage;
import com.belongi.api.modules.item.entity.ItemStatus;
import com.belongi.api.modules.item.entity.ItemType;
import com.belongi.api.modules.item.mapper.ItemMapper;
import com.belongi.api.modules.item.repository.ItemImageRepository;
import com.belongi.api.modules.item.repository.ItemRepository;
import com.belongi.api.modules.media.config.R2StorageProperties;
import com.belongi.api.modules.media.model.MediaFolder;
import com.belongi.api.modules.media.model.UploadedMedia;
import com.belongi.api.modules.media.service.MediaStorageService;
import com.belongi.api.modules.item.service.impl.ItemServiceImpl;
import com.belongi.api.modules.user.entity.User;
import com.belongi.api.modules.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock
    private ItemRepository itemRepository;
    @Mock
    private ItemImageRepository itemImageRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ItemMapper itemMapper;
    @Mock
    private MediaStorageService mediaStorageService;
    @Mock
    private R2StorageProperties r2StorageProperties;

    @InjectMocks
    private ItemServiceImpl itemService;

    private User owner;
    private Category activeCategory;
    private Item sampleItem;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(10L);
        owner.setFullName("Sachintha");

        activeCategory = new Category();
        activeCategory.setId(5L);
        activeCategory.setName("Wallets");
        activeCategory.setIsActive(true);

        sampleItem = new Item();
        sampleItem.setId(100L);
        sampleItem.setUser(owner);
        sampleItem.setCategory(activeCategory);
        sampleItem.setTitle("Black leather wallet");
        sampleItem.setDescription("Lost near library");
        sampleItem.setItemType(ItemType.LOST);
        sampleItem.setStatus(ItemStatus.OPEN);
        sampleItem.setLocationName("Main Library");
        sampleItem.setCity("Colombo 07");
        sampleItem.setEventDate(LocalDate.now());
    }

    @Test
    void createItem_validActiveCategory_savesItemWithOpenStatus() {
        CreateItemReqDTO request = new CreateItemReqDTO();
        request.setCategoryId(5L);
        request.setTitle("  Black wallet  ");
        request.setDescription("  Leather bifold  ");
        request.setItemType(ItemType.LOST);
        request.setLocationName("  Colombo 07  ");
        request.setCity("  Colombo  ");
        request.setEventDate(LocalDate.now());
        request.setContactPhone("   ");

        Item mapped = new Item();
        ItemDetailResponseDTO expectedDto = ItemDetailResponseDTO.builder()
                .id(100L)
                .status(ItemStatus.OPEN)
                .isOwner(true)
                .build();

        when(userRepository.findById(10L)).thenReturn(Optional.of(owner));
        when(categoryRepository.findById(5L)).thenReturn(Optional.of(activeCategory));
        when(itemMapper.toEntity(request)).thenReturn(mapped);
        when(itemRepository.save(any(Item.class))).thenAnswer(inv -> {
            Item saved = inv.getArgument(0);
            saved.setId(100L);
            return saved;
        });
        when(itemMapper.toDetailDTO(any(Item.class), eq(List.of()), eq(true))).thenReturn(expectedDto);

        ItemDetailResponseDTO result = itemService.createItem(10L, request);

        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getStatus()).isEqualTo(ItemStatus.OPEN);
        assertThat(result.isOwner()).isTrue();

        ArgumentCaptor<Item> captor = ArgumentCaptor.forClass(Item.class);
        verify(itemRepository).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("Black wallet");
        assertThat(captor.getValue().getDescription()).isEqualTo("Leather bifold");
        assertThat(captor.getValue().getContactPhone()).isNull();
        assertThat(captor.getValue().getStatus()).isEqualTo(ItemStatus.OPEN);
    }

    @Test
    void createItem_inactiveCategory_throwsBadRequest() {
        Category inactive = new Category();
        inactive.setId(6L);
        inactive.setIsActive(false);

        CreateItemReqDTO request = new CreateItemReqDTO();
        request.setCategoryId(6L);

        when(userRepository.findById(10L)).thenReturn(Optional.of(owner));
        when(categoryRepository.findById(6L)).thenReturn(Optional.of(inactive));

        assertThatThrownBy(() -> itemService.createItem(10L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("inactive");

        verify(itemRepository, never()).save(any());
    }

    @Test
    void uploadItemImages_exceedsMax4Limit_throwsBadRequestBeforeCallingR2() {
        List<MultipartFile> files = List.of(
                new MockMultipartFile("files", "a.jpg", "image/jpeg", new byte[]{1}),
                new MockMultipartFile("files", "b.jpg", "image/jpeg", new byte[]{2})
        );

        when(itemRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(sampleItem));
        when(itemImageRepository.countByItemId(100L)).thenReturn(3L);
        when(r2StorageProperties.getMaxItemImages()).thenReturn(4);

        assertThatThrownBy(() -> itemService.uploadItemImages(100L, 10L, files))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("1 more image");

        verifyNoInteractions(mediaStorageService);
    }

    @Test
    void uploadItemImages_nonOwner_throwsForbidden() {
        List<MultipartFile> files = List.of(
                new MockMultipartFile("files", "a.jpg", "image/jpeg", new byte[]{1})
        );

        when(itemRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(sampleItem));

        assertThatThrownBy(() -> itemService.uploadItemImages(100L, 999L, files))
                .isInstanceOf(ForbiddenException.class);

        verifyNoInteractions(mediaStorageService);
    }

    @Test
    void uploadItemImages_dbFailureAfterR2Upload_rollsBackUploadedR2Keys() {
        List<MultipartFile> files = List.of(
                new MockMultipartFile("files", "a.jpg", "image/jpeg", new byte[]{1})
        );
        UploadedMedia uploaded = UploadedMedia.builder()
                .url("https://cdn.example.com/belongi/items/a.jpg")
                .storageKey("belongi/items/a.jpg")
                .contentType("image/jpeg")
                .bytes(1L)
                .build();

        when(itemRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(sampleItem));
        when(itemImageRepository.countByItemId(100L)).thenReturn(0L);
        when(r2StorageProperties.getMaxItemImages()).thenReturn(4);
        when(mediaStorageService.uploadImages(files, MediaFolder.ITEMS, 4)).thenReturn(List.of(uploaded));
        when(itemImageRepository.saveAll(anyList())).thenThrow(new RuntimeException("DB write failed"));

        assertThatThrownBy(() -> itemService.uploadItemImages(100L, 10L, files))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("DB write failed");

        verify(mediaStorageService).deleteMediaBatch(List.of("belongi/items/a.jpg"));
    }

    @Test
    void deleteItemImage_removesFromR2AndCompactsDisplayOrder() {
        ItemImage target = new ItemImage();
        target.setId(1L);
        target.setItem(sampleItem);
        target.setStorageKey("belongi/items/first.jpg");
        target.setDisplayOrder(0);

        ItemImage remaining1 = new ItemImage();
        remaining1.setId(2L);
        remaining1.setItem(sampleItem);
        remaining1.setDisplayOrder(1);

        ItemImage remaining2 = new ItemImage();
        remaining2.setId(3L);
        remaining2.setItem(sampleItem);
        remaining2.setDisplayOrder(2);

        when(itemRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(sampleItem));
        when(itemImageRepository.findByIdAndItemId(1L, 100L)).thenReturn(Optional.of(target));
        when(itemImageRepository.findByItemIdOrderByDisplayOrderAsc(100L))
                .thenReturn(List.of(remaining1, remaining2));

        itemService.deleteItemImage(100L, 1L, 10L, false);

        verify(itemImageRepository).delete(target);
        verify(mediaStorageService).deleteMedia("belongi/items/first.jpg");
        assertThat(remaining1.getDisplayOrder()).isEqualTo(0);
        assertThat(remaining2.getDisplayOrder()).isEqualTo(1);
        verify(itemImageRepository).saveAll(List.of(remaining1, remaining2));
    }

    @Test
    void updateItemStatus_ownerTriesToSetResolved_throwsBadRequest() {
        UpdateItemStatusReqDTO request = new UpdateItemStatusReqDTO();
        request.setStatus(ItemStatus.RESOLVED);

        when(itemRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(sampleItem));

        assertThatThrownBy(() -> itemService.updateItemStatus(100L, 10L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("OPEN or CLOSED");

        verify(itemRepository, never()).save(any());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getItemsFeed_parentCategory_includesSubcategoryIds() {
        when(categoryRepository.findIdsByParentId(1L)).thenReturn(List.of(5L, 6L));
        Page<Item> page = new PageImpl<>(List.of(sampleItem));
        when(itemRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        ItemImage thumb = new ItemImage();
        thumb.setItem(sampleItem);
        thumb.setImageUrl("https://cdn.example.com/thumb.jpg");
        thumb.setDisplayOrder(0);
        when(itemImageRepository.findByItemIdInOrderByItemIdAscDisplayOrderAsc(List.of(100L)))
                .thenReturn(List.of(thumb));

        ItemSummaryResponseDTO summary = ItemSummaryResponseDTO.builder()
                .id(100L)
                .thumbnailUrl("https://cdn.example.com/thumb.jpg")
                .imageCount(1)
                .build();
        when(itemMapper.toSummaryDTO(sampleItem, "https://cdn.example.com/thumb.jpg", 1))
                .thenReturn(summary);

        PagedResponse<ItemSummaryResponseDTO> result =
                itemService.getItemsFeed(0, 10, ItemType.LOST, 1L, "Colombo", "wallet");

        verify(categoryRepository).findIdsByParentId(1L);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getThumbnailUrl()).isEqualTo("https://cdn.example.com/thumb.jpg");
    }

    @Test
    void getItemById_removedItem_hiddenForRegularUserVisibleForAdmin() {
        sampleItem.setStatus(ItemStatus.REMOVED);
        when(itemRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(sampleItem));

        assertThatThrownBy(() -> itemService.getItemById(100L, 10L, false))
                .isInstanceOf(ResourceNotFoundException.class);

        when(itemImageRepository.findByItemIdOrderByDisplayOrderAsc(100L)).thenReturn(List.of());
        ItemDetailResponseDTO adminView = ItemDetailResponseDTO.builder()
                .id(100L)
                .status(ItemStatus.REMOVED)
                .isOwner(true)
                .build();
        when(itemMapper.toDetailDTO(sampleItem, List.of(), true)).thenReturn(adminView);

        ItemDetailResponseDTO result = itemService.getItemById(100L, 10L, true);
        assertThat(result.getStatus()).isEqualTo(ItemStatus.REMOVED);
    }

    @Test
    void deleteItem_nonOwnerRegularUser_throwsForbidden() {
        when(itemRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(sampleItem));

        assertThatThrownBy(() -> itemService.deleteItem(100L, 999L, false))
                .isInstanceOf(ForbiddenException.class);

        verify(itemRepository, never()).save(any());
    }
}
