package com.belongi.api.modules.item.mapper;

import com.belongi.api.modules.item.dto.request.CreateItemReqDTO;
import com.belongi.api.modules.item.dto.response.ItemDetailResponseDTO;
import com.belongi.api.modules.item.dto.response.ItemImageResponseDTO;
import com.belongi.api.modules.item.dto.response.ItemReporterResponseDTO;
import com.belongi.api.modules.item.dto.response.ItemSummaryResponseDTO;
import com.belongi.api.modules.item.entity.Item;
import com.belongi.api.modules.item.entity.ItemImage;
import com.belongi.api.modules.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ItemMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "status", constant = "OPEN")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Item toEntity(CreateItemReqDTO request);

    ItemImageResponseDTO toImageResponseDTO(ItemImage image);

    ItemReporterResponseDTO toReporterResponseDTO(User user);

    @Mapping(target = "categoryId", source = "item.category.id")
    @Mapping(target = "categoryName", source = "item.category.name")
    @Mapping(target = "thumbnailUrl", source = "thumbnailUrl")
    @Mapping(target = "imageCount", source = "imageCount")
    ItemSummaryResponseDTO toSummaryDTO(Item item, String thumbnailUrl, int imageCount);

    @Mapping(target = "categoryId", source = "item.category.id")
    @Mapping(target = "categoryName", source = "item.category.name")
    @Mapping(target = "parentCategoryId", expression = "java(item.getCategory().getParent() != null ? item.getCategory().getParent().getId() : null)")
    @Mapping(target = "parentCategoryName", expression = "java(item.getCategory().getParent() != null ? item.getCategory().getParent().getName() : null)")
    @Mapping(target = "images", source = "images")
    @Mapping(target = "reporter", source = "item.user")
    @Mapping(target = "isOwner", source = "isOwner")
    ItemDetailResponseDTO toDetailDTO(Item item, List<ItemImageResponseDTO> images, boolean isOwner);
}
