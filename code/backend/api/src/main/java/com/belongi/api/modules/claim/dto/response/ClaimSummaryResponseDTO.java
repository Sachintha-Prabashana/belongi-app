package com.belongi.api.modules.claim.dto.response;

import com.belongi.api.modules.claim.entity.ClaimStatus;
import com.belongi.api.modules.claim.entity.OwnershipProofType;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ClaimSummaryResponseDTO {
    private Long id;
    private ClaimStatus status;
    private OwnershipProofType ownershipProofType;
    private String description;
    private String identifyingDetails;
    private String reviewNote;
    private ClaimItemPreviewDTO item;
    private Long lostItemId;
    private ClaimPartyResponseDTO claimant;
    private int attachmentCount;
    private Instant handoverCodeExpiresAt;
    private Instant createdAt;
    private Instant updatedAt;
}
