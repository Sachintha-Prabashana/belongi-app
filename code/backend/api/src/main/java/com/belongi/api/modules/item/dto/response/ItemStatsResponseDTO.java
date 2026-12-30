package com.belongi.api.modules.item.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ItemStatsResponseDTO {
    private long openFoundCount;
    private long openLostCount;
    private long resolvedCount;
}
