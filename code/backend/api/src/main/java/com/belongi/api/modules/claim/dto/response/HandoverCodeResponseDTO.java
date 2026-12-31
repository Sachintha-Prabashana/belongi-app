package com.belongi.api.modules.claim.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class HandoverCodeResponseDTO {
    private Long claimId;
    private String handoverCode;
    private Instant expiresAt;
}
