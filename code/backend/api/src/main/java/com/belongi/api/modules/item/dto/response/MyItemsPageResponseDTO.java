package com.belongi.api.modules.item.dto.response;

import com.belongi.api.common.response.PagedResponse;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MyItemsPageResponseDTO {
    private PagedResponse<ItemSummaryResponseDTO> page;
    private long totalCount;
    private long openCount;
    private long resolvedCount;
    private long closedCount;
}
