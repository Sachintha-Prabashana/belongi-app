package com.belongi.api.modules.claim.controller;

import com.belongi.api.common.response.ApiResponse;
import com.belongi.api.common.response.PagedResponse;
import com.belongi.api.common.security.AuthenticatedUser;
import com.belongi.api.common.security.CurrentUser;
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
import com.belongi.api.modules.claim.service.ClaimService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    @PostMapping("/claims")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<ClaimDetailResponseDTO>> createClaim(
            @CurrentUser AuthenticatedUser currentUser,
            @Valid @RequestBody CreateClaimReqDTO request
    ) {
        ClaimDetailResponseDTO result = claimService.createClaim(currentUser.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<ClaimDetailResponseDTO>builder()
                        .success(true)
                        .data(result)
                        .timestamp(Instant.now())
                        .build());
    }

    @PostMapping(value = "/claims/{id}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<List<ClaimAttachmentResponseDTO>>> uploadAttachments(
            @PathVariable Long id,
            @CurrentUser AuthenticatedUser currentUser,
            @RequestPart("files") List<MultipartFile> files
    ) {
        List<ClaimAttachmentResponseDTO> result = claimService.uploadAttachments(id, currentUser.id(), files);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<List<ClaimAttachmentResponseDTO>>builder()
                        .success(true)
                        .data(result)
                        .timestamp(Instant.now())
                        .build());
    }

    @DeleteMapping("/claims/{id}/attachments/{attachmentId}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteAttachment(
            @PathVariable Long id,
            @PathVariable Long attachmentId,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        claimService.deleteAttachment(id, attachmentId, currentUser.id(), currentUser.isAdmin());
        return ResponseEntity.ok(ApiResponse.<Map<String, String>>builder()
                .success(true)
                .data(Map.of("message", "Claim attachment deleted successfully"))
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/claims/my")
    public ResponseEntity<ApiResponse<MyClaimsPageResponseDTO>> getMyClaims(
            @CurrentUser AuthenticatedUser currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) ClaimStatus status
    ) {
        MyClaimsPageResponseDTO result = claimService.getMyClaims(currentUser.id(), page, size, status);
        return ResponseEntity.ok(ApiResponse.<MyClaimsPageResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/claims/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AdminClaimsPageResponseDTO>> getAdminClaimsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) ClaimStatus status,
            @RequestParam(required = false) String q
    ) {
        AdminClaimsPageResponseDTO result = claimService.getAdminClaimsPage(page, size, status, q);
        return ResponseEntity.ok(ApiResponse.<AdminClaimsPageResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/items/{itemId}/claims")
    public ResponseEntity<ApiResponse<PagedResponse<ClaimSummaryResponseDTO>>> getClaimsForItem(
            @PathVariable Long itemId,
            @CurrentUser AuthenticatedUser currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) ClaimStatus status
    ) {
        PagedResponse<ClaimSummaryResponseDTO> result = claimService.getClaimsForItem(
                itemId,
                currentUser.id(),
                currentUser.isAdmin(),
                page,
                size,
                status
        );
        return ResponseEntity.ok(ApiResponse.<PagedResponse<ClaimSummaryResponseDTO>>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/claims/{id}")
    public ResponseEntity<ApiResponse<ClaimDetailResponseDTO>> getClaimById(
            @PathVariable Long id,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        ClaimDetailResponseDTO result = claimService.getClaimById(id, currentUser.id(), currentUser.isAdmin());
        return ResponseEntity.ok(ApiResponse.<ClaimDetailResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @PatchMapping("/claims/{id}/review")
    public ResponseEntity<ApiResponse<ClaimDetailResponseDTO>> reviewClaim(
            @PathVariable Long id,
            @CurrentUser AuthenticatedUser currentUser,
            @Valid @RequestBody ReviewClaimReqDTO request
    ) {
        ClaimDetailResponseDTO result = claimService.reviewClaim(
                id,
                currentUser.id(),
                currentUser.isAdmin(),
                request
        );
        return ResponseEntity.ok(ApiResponse.<ClaimDetailResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @PostMapping("/claims/{id}/handover-code")
    public ResponseEntity<ApiResponse<HandoverCodeResponseDTO>> generateHandoverCode(
            @PathVariable Long id,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        HandoverCodeResponseDTO result = claimService.generateHandoverCode(id, currentUser.id());
        return ResponseEntity.ok(ApiResponse.<HandoverCodeResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @PostMapping("/claims/{id}/verify-handover")
    public ResponseEntity<ApiResponse<ClaimDetailResponseDTO>> verifyHandover(
            @PathVariable Long id,
            @CurrentUser AuthenticatedUser currentUser,
            @Valid @RequestBody VerifyHandoverReqDTO request
    ) {
        ClaimDetailResponseDTO result = claimService.verifyHandover(
                id,
                currentUser.id(),
                currentUser.isAdmin(),
                request
        );
        return ResponseEntity.ok(ApiResponse.<ClaimDetailResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }

    @PatchMapping("/claims/{id}/withdraw")
    public ResponseEntity<ApiResponse<ClaimDetailResponseDTO>> withdrawClaim(
            @PathVariable Long id,
            @CurrentUser AuthenticatedUser currentUser
    ) {
        ClaimDetailResponseDTO result = claimService.withdrawClaim(id, currentUser.id());
        return ResponseEntity.ok(ApiResponse.<ClaimDetailResponseDTO>builder()
                .success(true)
                .data(result)
                .timestamp(Instant.now())
                .build());
    }
}
