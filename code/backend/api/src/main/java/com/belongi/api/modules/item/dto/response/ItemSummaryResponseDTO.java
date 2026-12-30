package com.belongi.api.modules.item.dto.response;

import com.belongi.api.modules.item.entity.ItemStatus;
import com.belongi.api.modules.item.entity.ItemType;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
public class ItemSummaryResponseDTO {
    private Long id;
    private String title;
    private ItemType itemType;
    private ItemStatus status;
    private Long categoryId;
    private String categoryName;
    private String locationName;
    private String city;
    private LocalDate eventDate;
    private String thumbnailUrl;
    private int imageCount;
    private Instant createdAt;
}
