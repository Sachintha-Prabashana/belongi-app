package com.belongi.api.modules.claim.mapper;

import com.belongi.api.modules.claim.dto.response.ClaimAttachmentResponseDTO;
import com.belongi.api.modules.claim.dto.response.ClaimDetailResponseDTO;
import com.belongi.api.modules.claim.dto.response.ClaimItemPreviewDTO;
import com.belongi.api.modules.claim.dto.response.ClaimPartyResponseDTO;
import com.belongi.api.modules.claim.dto.response.ClaimSummaryResponseDTO;
import com.belongi.api.modules.claim.entity.Claim;
import com.belongi.api.modules.claim.entity.ClaimAttachment;
import com.belongi.api.modules.item.entity.Item;
import com.belongi.api.modules.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClaimMapper {

    ClaimAttachmentResponseDTO toAttachmentResponseDTO(ClaimAttachment attachment);

    ClaimPartyResponseDTO toPartyDTO(User user);

    @Mapping(target = "thumbnailUrl", source = "thumbnailUrl")
    ClaimItemPreviewDTO toItemPreviewDTO(Item item, String thumbnailUrl);

    @Mapping(target = "id", source = "claim.id")
    @Mapping(target = "status", source = "claim.status")
    @Mapping(target = "item", source = "itemPreview")
    @Mapping(target = "lostItemId", source = "claim.lostItem.id")
    @Mapping(target = "claimant", source = "claim.claimant")
    @Mapping(target = "attachmentCount", source = "attachmentCount")
    ClaimSummaryResponseDTO toSummaryDTO(Claim claim, ClaimItemPreviewDTO itemPreview, int attachmentCount);

    @Mapping(target = "id", source = "claim.id")
    @Mapping(target = "status", source = "claim.status")
    @Mapping(target = "item", source = "itemPreview")
    @Mapping(target = "lostItem", source = "lostItemPreview")
    @Mapping(target = "claimant", source = "claim.claimant")
    @Mapping(target = "finder", source = "claim.item.user")
    @Mapping(target = "attachments", source = "attachments")
    @Mapping(target = "reviewedBy", source = "claim.reviewedBy")
    @Mapping(target = "hasActiveHandoverCode", source = "hasActiveHandoverCode")
    @Mapping(target = "viewerIsClaimant", source = "isClaimant")
    @Mapping(target = "viewerIsFinder", source = "isFinder")
    ClaimDetailResponseDTO toDetailDTO(
            Claim claim,
            ClaimItemPreviewDTO itemPreview,
            ClaimItemPreviewDTO lostItemPreview,
            List<ClaimAttachmentResponseDTO> attachments,
            boolean hasActiveHandoverCode,
            boolean isClaimant,
            boolean isFinder
    );
}
