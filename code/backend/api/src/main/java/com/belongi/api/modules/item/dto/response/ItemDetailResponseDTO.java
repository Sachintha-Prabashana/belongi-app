package com.belongi.api.modules.item.dto.response;

import com.belongi.api.modules.item.entity.ItemStatus;
import com.belongi.api.modules.item.entity.ItemType;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class ItemDetailResponseDTO {
    private Long id;
    private String title;
    private String description;
    private ItemType itemType;
    private ItemStatus status;
    private Long categoryId;
    private String categoryName;
    private Long parentCategoryId;
    private String parentCategoryName;
    private String locationName;
    private String city;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDate eventDate;
    private String contactPhone;
    private List<ItemImageResponseDTO> images;
    private ItemReporterResponseDTO reporter;

    @JsonProperty("isOwner")
    @Getter(onMethod_ = @JsonProperty("isOwner"))
    private boolean isOwner;

    private Instant createdAt;
    private Instant updatedAt;
}
