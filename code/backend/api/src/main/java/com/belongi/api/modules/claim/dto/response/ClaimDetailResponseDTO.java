package com.belongi.api.modules.claim.dto.response;

import com.belongi.api.modules.claim.entity.ClaimStatus;
import com.belongi.api.modules.claim.entity.OwnershipProofType;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class ClaimDetailResponseDTO {
    private Long id;
    private ClaimStatus status;
    private ClaimItemPreviewDTO item;
    private ClaimItemPreviewDTO lostItem;
    private ClaimPartyResponseDTO claimant;
    private ClaimPartyResponseDTO finder;
    private String description;
    private String lostLocation;
    private LocalDate lostDate;
    private String identifyingDetails;
    private OwnershipProofType ownershipProofType;
    private List<ClaimAttachmentResponseDTO> attachments;
    private ClaimPartyResponseDTO reviewedBy;
    private Instant reviewedAt;
    private String reviewNote;
    private boolean hasActiveHandoverCode;
    private Instant handoverCodeExpiresAt;
    private Instant handoverConfirmedAt;

    @JsonProperty("isClaimant")
    @Getter(onMethod_ = @JsonProperty("isClaimant"))
    private boolean viewerIsClaimant;

    @JsonProperty("isFinder")
    @Getter(onMethod_ = @JsonProperty("isFinder"))
    private boolean viewerIsFinder;

    private Instant createdAt;
    private Instant updatedAt;
}
