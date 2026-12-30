package com.belongi.api.modules.item.service;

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
import com.belongi.api.modules.item.entity.ItemStatus;
import com.belongi.api.modules.item.entity.ItemType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ItemService {

    ItemDetailResponseDTO createItem(Long currentUserId, CreateItemReqDTO request);

    PagedResponse<ItemSummaryResponseDTO> getItemsFeed(
            int page,
            int size,
            ItemType type,
            Long categoryId,
            String city,
            String query
    );

    ItemStatsResponseDTO getItemsSummary();

    MyItemsPageResponseDTO getMyItems(
            Long currentUserId,
            int page,
            int size,
            ItemType type,
            ItemStatus status
    );

    ItemDetailResponseDTO getItemById(Long id, Long currentUserId, boolean isAdmin);

    ItemDetailResponseDTO updateItem(Long id, Long currentUserId, UpdateItemReqDTO request);

    ItemDetailResponseDTO updateItemStatus(Long id, Long currentUserId, UpdateItemStatusReqDTO request);

    void deleteItem(Long id, Long currentUserId, boolean isAdmin);

    List<ItemImageResponseDTO> uploadItemImages(Long itemId, Long currentUserId, List<MultipartFile> files);

    void deleteItemImage(Long itemId, Long imageId, Long currentUserId, boolean isAdmin);

    PagedResponse<ItemSummaryResponseDTO> getAdminItemsPage(
            int page,
            int size,
            ItemType type,
            ItemStatus status,
            String query
    );

    ItemDetailResponseDTO moderateItemStatus(Long id, ModerateItemStatusReqDTO request);
}
