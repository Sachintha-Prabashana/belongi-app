package com.belongi.api.modules.claim.dto.response;

import com.belongi.api.common.response.PagedResponse;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminClaimsPageResponseDTO {
    private PagedResponse<ClaimSummaryResponseDTO> page;
    private long totalCount;
    private long pendingCount;
    private long approvedCount;
    private long completedCount;
}
