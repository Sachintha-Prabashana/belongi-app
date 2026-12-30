package com.belongi.api.item.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ItemImageResponseDTO {
    private Long id;
    private String imageUrl;
    private Integer displayOrder;
    private Instant createdAt;
}
