package com.belongi.api.modules.claim.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ClaimAttachmentResponseDTO {
    private Long id;
    private String fileUrl;
    private String fileType;
    private String fileName;
    private Instant createdAt;
}
