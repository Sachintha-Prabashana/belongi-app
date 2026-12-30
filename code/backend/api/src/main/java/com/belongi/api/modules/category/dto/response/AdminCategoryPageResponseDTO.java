package com.belongi.api.modules.category.dto.response;

import com.belongi.api.common.response.PagedResponse;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminCategoryPageResponseDTO {
    private PagedResponse<AdminCategoryNodeResponseDTO> page;
    private long totalCategories;
    private long activeCategories;
    private long inactiveCategories;
}
