package com.belongi.api.modules.item.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ItemReporterResponseDTO {
    private Long id;
    private String fullName;
    private String profileImageUrl;
}
