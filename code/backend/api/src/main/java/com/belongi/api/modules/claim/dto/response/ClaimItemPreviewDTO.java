package com.belongi.api.modules.claim.dto.response;

import com.belongi.api.modules.item.entity.ItemStatus;
import com.belongi.api.modules.item.entity.ItemType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ClaimItemPreviewDTO {
    private Long id;
    private String title;
    private ItemType itemType;
    private ItemStatus status;
    private String city;
    private String thumbnailUrl;
}
