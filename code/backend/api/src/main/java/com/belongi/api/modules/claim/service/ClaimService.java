package com.belongi.api.modules.claim.service;

import com.belongi.api.common.response.PagedResponse;
import com.belongi.api.modules.claim.dto.request.CreateClaimReqDTO;
import com.belongi.api.modules.claim.dto.request.ReviewClaimReqDTO;
import com.belongi.api.modules.claim.dto.request.VerifyHandoverReqDTO;
import com.belongi.api.modules.claim.dto.response.AdminClaimsPageResponseDTO;
import com.belongi.api.modules.claim.dto.response.ClaimAttachmentResponseDTO;
import com.belongi.api.modules.claim.dto.response.ClaimDetailResponseDTO;
import com.belongi.api.modules.claim.dto.response.ClaimSummaryResponseDTO;
import com.belongi.api.modules.claim.dto.response.HandoverCodeResponseDTO;
import com.belongi.api.modules.claim.dto.response.MyClaimsPageResponseDTO;
import com.belongi.api.modules.claim.entity.ClaimStatus;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ClaimService {

    ClaimDetailResponseDTO createClaim(Long currentUserId, CreateClaimReqDTO request);

    List<ClaimAttachmentResponseDTO> uploadAttachments(
            Long claimId,
            Long currentUserId,
            List<MultipartFile> files
    );

    void deleteAttachment(
            Long claimId,
            Long attachmentId,
            Long currentUserId,
            boolean isAdmin
    );

    MyClaimsPageResponseDTO getMyClaims(
            Long currentUserId,
            int page,
            int size,
            ClaimStatus status
    );

    PagedResponse<ClaimSummaryResponseDTO> getClaimsForItem(
            Long itemId,
            Long currentUserId,
            boolean isAdmin,
            int page,
            int size,
            ClaimStatus status
    );

    ClaimDetailResponseDTO getClaimById(
            Long claimId,
            Long currentUserId,
            boolean isAdmin
    );

    ClaimDetailResponseDTO reviewClaim(
            Long claimId,
            Long currentUserId,
            boolean isAdmin,
            ReviewClaimReqDTO request
    );

    HandoverCodeResponseDTO generateHandoverCode(
            Long claimId,
            Long currentUserId
    );

    ClaimDetailResponseDTO verifyHandover(
            Long claimId,
            Long currentUserId,
            boolean isAdmin,
            VerifyHandoverReqDTO request
    );

    ClaimDetailResponseDTO withdrawClaim(
            Long claimId,
            Long currentUserId
    );

    AdminClaimsPageResponseDTO getAdminClaimsPage(
            int page,
            int size,
            ClaimStatus status,
            String query
    );
}
