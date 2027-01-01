package com.belongi.api.modules.claim.service.impl;

import com.belongi.api.common.exception.BadRequestException;
import com.belongi.api.common.exception.ConflictException;
import com.belongi.api.common.exception.ForbiddenException;
import com.belongi.api.common.exception.ResourceNotFoundException;
import com.belongi.api.common.response.PagedResponse;
import com.belongi.api.modules.claim.dto.request.CreateClaimReqDTO;
import com.belongi.api.modules.claim.dto.request.ReviewClaimReqDTO;
import com.belongi.api.modules.claim.dto.request.VerifyHandoverReqDTO;
import com.belongi.api.modules.claim.dto.response.AdminClaimsPageResponseDTO;
import com.belongi.api.modules.claim.dto.response.ClaimAttachmentResponseDTO;
import com.belongi.api.modules.claim.dto.response.ClaimDetailResponseDTO;
import com.belongi.api.modules.claim.dto.response.ClaimItemPreviewDTO;
import com.belongi.api.modules.claim.dto.response.ClaimSummaryResponseDTO;
import com.belongi.api.modules.claim.dto.response.HandoverCodeResponseDTO;
import com.belongi.api.modules.claim.dto.response.MyClaimsPageResponseDTO;
import com.belongi.api.modules.claim.entity.Claim;
import com.belongi.api.modules.claim.entity.ClaimAttachment;
import com.belongi.api.modules.claim.entity.ClaimStatus;
import com.belongi.api.modules.claim.mapper.ClaimMapper;
import com.belongi.api.modules.claim.repository.ClaimAttachmentRepository;
import com.belongi.api.modules.claim.repository.ClaimRepository;
import com.belongi.api.modules.claim.repository.ClaimSpecifications;
import com.belongi.api.modules.claim.service.ClaimService;
import com.belongi.api.modules.item.entity.Item;
import com.belongi.api.modules.item.entity.ItemImage;
import com.belongi.api.modules.item.entity.ItemStatus;
import com.belongi.api.modules.item.entity.ItemType;
import com.belongi.api.modules.item.repository.ItemImageRepository;
import com.belongi.api.modules.item.repository.ItemRepository;
import com.belongi.api.modules.media.config.R2StorageProperties;
import com.belongi.api.modules.media.model.MediaFolder;
import com.belongi.api.modules.media.model.UploadedMedia;
import com.belongi.api.modules.media.service.MediaStorageService;
import com.belongi.api.modules.user.entity.User;
import com.belongi.api.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClaimServiceImpl implements ClaimService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final Duration HANDOVER_CODE_TTL = Duration.ofHours(24);
    private static final Set<ClaimStatus> ACTIVE_CLAIM_STATUSES = Set.of(
            ClaimStatus.PENDING,
            ClaimStatus.APPROVED
    );
    private static final String AUTO_REJECT_NOTE =
            "Item has been returned to its verified owner.";

    private final SecureRandom secureRandom = new SecureRandom();

    private final ClaimRepository claimRepository;
    private final ClaimAttachmentRepository claimAttachmentRepository;
    private final ItemRepository itemRepository;
    private final ItemImageRepository itemImageRepository;
    private final UserRepository userRepository;
    private final ClaimMapper claimMapper;
    private final MediaStorageService mediaStorageService;
    private final R2StorageProperties r2StorageProperties;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public ClaimDetailResponseDTO createClaim(Long currentUserId, CreateClaimReqDTO request) {
        User claimant = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Item targetItem = itemRepository.findByIdWithDetails(request.getItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        if (targetItem.getItemType() != ItemType.FOUND) {
            throw new BadRequestException("Claims can only be submitted on FOUND items");
        }
        if (targetItem.getStatus() != ItemStatus.OPEN) {
            throw new BadRequestException("This item is no longer open for claims");
        }
        if (targetItem.getUser().getId().equals(currentUserId)) {
            throw new BadRequestException("You cannot submit a claim on your own item");
        }

        boolean hasActiveClaim = claimRepository.existsByItemIdAndClaimantIdAndStatusIn(
                targetItem.getId(),
                currentUserId,
                ACTIVE_CLAIM_STATUSES
        );
        if (hasActiveClaim) {
            throw new ConflictException("You already have an active claim on this item");
        }

        Item linkedLostItem = null;
        if (request.getLostItemId() != null) {
            linkedLostItem = itemRepository.findByIdWithDetails(request.getLostItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Linked lost item not found"));
            if (!linkedLostItem.getUser().getId().equals(currentUserId)) {
                throw new ForbiddenException("Linked lost item must belong to you");
            }
            if (linkedLostItem.getItemType() != ItemType.LOST || linkedLostItem.getStatus() != ItemStatus.OPEN) {
                throw new BadRequestException("Linked item must be an OPEN LOST report");
            }
        }

        Claim claim = new Claim();
        claim.setItem(targetItem);
        claim.setLostItem(linkedLostItem);
        claim.setClaimant(claimant);
        claim.setDescription(request.getDescription().trim());
        claim.setLostLocation(trimToNull(request.getLostLocation()));
        claim.setLostDate(request.getLostDate());
        claim.setIdentifyingDetails(request.getIdentifyingDetails().trim());
        claim.setOwnershipProofType(request.getOwnershipProofType());
        claim.setStatus(ClaimStatus.PENDING);

        Claim saved = claimRepository.save(claim);
        return buildDetailDTO(saved, currentUserId, false);
    }

    @Override
    @Transactional
    public List<ClaimAttachmentResponseDTO> uploadAttachments(
            Long claimId,
            Long currentUserId,
            List<MultipartFile> files
    ) {
        if (files == null || files.isEmpty()) {
            throw new BadRequestException("At least one attachment file is required");
        }

        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        if (currentUserId == null || !claim.getClaimant().getId().equals(currentUserId)) {
            throw new ForbiddenException("Only the claimant can upload proof attachments");
        }
        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new BadRequestException("Proof attachments can only be added while the claim is PENDING");
        }

        int existingCount = (int) claimAttachmentRepository.countByClaimId(claimId);
        int maxAllowed = r2StorageProperties.getMaxItemImages();
        int remainingSlots = maxAllowed - existingCount;

        if (remainingSlots <= 0) {
            throw new BadRequestException("Maximum of " + maxAllowed + " proof attachments allowed per claim");
        }
        if (files.size() > remainingSlots) {
            throw new BadRequestException(
                    "You can only upload " + remainingSlots + " more attachment(s) for this claim (max " + maxAllowed + ")"
            );
        }

        List<UploadedMedia> uploadedList =
                mediaStorageService.uploadImages(files, MediaFolder.CLAIMS, remainingSlots);

        List<String> uploadedKeys = uploadedList.stream()
                .map(UploadedMedia::getStorageKey)
                .filter(StringUtils::hasText)
                .toList();

        List<ClaimAttachment> toSave = new ArrayList<>(uploadedList.size());
        for (int i = 0; i < uploadedList.size(); i++) {
            UploadedMedia uploaded = uploadedList.get(i);
            MultipartFile sourceFile = files.get(i);

            ClaimAttachment attachment = new ClaimAttachment();
            attachment.setClaim(claim);
            attachment.setFileUrl(uploaded.getUrl());
            attachment.setStorageKey(uploaded.getStorageKey());
            attachment.setFileType(truncate(uploaded.getContentType(), 30, "image/jpeg"));
            attachment.setFileName(truncate(sourceFile.getOriginalFilename(), 255, "proof_" + (existingCount + i + 1)));
            toSave.add(attachment);
        }

        try {
            List<ClaimAttachment> saved = claimAttachmentRepository.saveAll(toSave);
            return saved.stream()
                    .map(claimMapper::toAttachmentResponseDTO)
                    .toList();
        } catch (RuntimeException ex) {
            log.error("Failed to save claim attachments for claimId={}, rolling back {} R2 object(s)",
                    claimId, uploadedKeys.size(), ex);
            mediaStorageService.deleteMediaBatch(uploadedKeys);
            throw ex;
        }
    }

    @Override
    @Transactional
    public void deleteAttachment(
            Long claimId,
            Long attachmentId,
            Long currentUserId,
            boolean isAdmin
    ) {
        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        boolean isClaimant = currentUserId != null && claim.getClaimant().getId().equals(currentUserId);
        if (!isClaimant && !isAdmin) {
            throw new ForbiddenException("You do not have permission to delete this attachment");
        }
        if (claim.getStatus() != ClaimStatus.PENDING && !isAdmin) {
            throw new BadRequestException("Proof attachments can only be removed while the claim is PENDING");
        }

        ClaimAttachment attachment = claimAttachmentRepository.findByIdAndClaimId(attachmentId, claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim attachment not found"));

        String storageKey = attachment.getStorageKey();
        claimAttachmentRepository.delete(attachment);

        if (StringUtils.hasText(storageKey)) {
            mediaStorageService.deleteMedia(storageKey);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public MyClaimsPageResponseDTO getMyClaims(
            Long currentUserId,
            int page,
            int size,
            ClaimStatus status
    ) {
        Pageable pageable = buildPageable(page, size);
        Specification<Claim> spec = ClaimSpecifications.withFilters(currentUserId, null, status, null);
        Page<Claim> claimPage = claimRepository.findAll(spec, pageable);

        return MyClaimsPageResponseDTO.builder()
                .page(toPagedSummaryResponse(claimPage))
                .totalCount(claimRepository.countByClaimantId(currentUserId))
                .pendingCount(claimRepository.countByClaimantIdAndStatus(currentUserId, ClaimStatus.PENDING))
                .approvedCount(claimRepository.countByClaimantIdAndStatus(currentUserId, ClaimStatus.APPROVED))
                .completedCount(claimRepository.countByClaimantIdAndStatus(currentUserId, ClaimStatus.COMPLETED))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ClaimSummaryResponseDTO> getClaimsForItem(
            Long itemId,
            Long currentUserId,
            boolean isAdmin,
            int page,
            int size,
            ClaimStatus status
    ) {
        Item item = itemRepository.findByIdWithDetails(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        boolean isFinder = currentUserId != null && item.getUser().getId().equals(currentUserId);
        if (!isFinder && !isAdmin) {
            throw new ForbiddenException("Only the item owner or an administrator can view claims for this item");
        }

        Pageable pageable = buildPageable(page, size);
        Specification<Claim> spec = ClaimSpecifications.withFilters(null, itemId, status, null);
        Page<Claim> claimPage = claimRepository.findAll(spec, pageable);
        return toPagedSummaryResponse(claimPage);
    }

    @Override
    @Transactional(readOnly = true)
    public ClaimDetailResponseDTO getClaimById(Long claimId, Long currentUserId, boolean isAdmin) {
        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        assertPartyAccess(claim, currentUserId, isAdmin);
        return buildDetailDTO(claim, currentUserId, isAdmin);
    }

    @Override
    @Transactional
    public ClaimDetailResponseDTO reviewClaim(
            Long claimId,
            Long currentUserId,
            boolean isAdmin,
            ReviewClaimReqDTO request
    ) {
        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        boolean isFinder = currentUserId != null && claim.getItem().getUser().getId().equals(currentUserId);
        if (!isFinder && !isAdmin) {
            throw new ForbiddenException("Only the item owner or an administrator can review this claim");
        }

        ClaimStatus decision = request.getDecision();
        if (decision != ClaimStatus.APPROVED && decision != ClaimStatus.REJECTED) {
            throw new BadRequestException("Review decision must be APPROVED or REJECTED");
        }

        ClaimStatus currentStatus = claim.getStatus();
        if (currentStatus == ClaimStatus.COMPLETED
                || currentStatus == ClaimStatus.WITHDRAWN
                || currentStatus == ClaimStatus.REJECTED) {
            throw new BadRequestException("Cannot review a claim in status " + currentStatus);
        }
        if (currentStatus == ClaimStatus.APPROVED && decision == ClaimStatus.APPROVED) {
            throw new BadRequestException("Claim is already approved");
        }

        Instant now = Instant.now();
        User reviewer = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewer user not found"));

        if (decision == ClaimStatus.APPROVED) {
            if (claim.getItem().getStatus() != ItemStatus.OPEN) {
                throw new BadRequestException("Item must be OPEN to approve a claim");
            }
            boolean anotherApprovedExists = claimRepository.existsByItemIdAndStatusAndIdNot(
                    claim.getItem().getId(),
                    ClaimStatus.APPROVED,
                    claim.getId()
            );
            if (anotherApprovedExists) {
                throw new ConflictException("Another claim on this item is already approved and awaiting handover");
            }

            String otp = generateSixDigitCode();
            claim.setHandoverCodeHash(passwordEncoder.encode(otp));
            claim.setHandoverCodeExpiresAt(now.plus(HANDOVER_CODE_TTL));
        } else {
            claim.setHandoverCodeHash(null);
            claim.setHandoverCodeExpiresAt(null);
        }

        claim.setStatus(decision);
        claim.setReviewedBy(reviewer);
        claim.setReviewedAt(now);
        claim.setReviewNote(trimToNull(request.getReviewNote()));

        Claim saved = claimRepository.save(claim);
        return buildDetailDTO(saved, currentUserId, isAdmin);
    }

    @Override
    @Transactional
    public HandoverCodeResponseDTO generateHandoverCode(Long claimId, Long currentUserId) {
        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        if (currentUserId == null || !claim.getClaimant().getId().equals(currentUserId)) {
            throw new ForbiddenException("Only the claimant can generate the handover verification code");
        }
        if (claim.getStatus() != ClaimStatus.APPROVED) {
            throw new BadRequestException("Handover code can only be generated for an APPROVED claim");
        }

        String otp = generateSixDigitCode();
        Instant expiresAt = Instant.now().plus(HANDOVER_CODE_TTL);

        claim.setHandoverCodeHash(passwordEncoder.encode(otp));
        claim.setHandoverCodeExpiresAt(expiresAt);
        claimRepository.save(claim);

        return HandoverCodeResponseDTO.builder()
                .claimId(claim.getId())
                .handoverCode(otp)
                .expiresAt(expiresAt)
                .build();
    }

    @Override
    @Transactional
    public ClaimDetailResponseDTO verifyHandover(
            Long claimId,
            Long currentUserId,
            boolean isAdmin,
            VerifyHandoverReqDTO request
    ) {
        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        boolean isFinder = currentUserId != null && claim.getItem().getUser().getId().equals(currentUserId);
        if (!isFinder && !isAdmin) {
            throw new ForbiddenException("Only the item owner or an administrator can confirm handover");
        }
        if (claim.getStatus() != ClaimStatus.APPROVED) {
            throw new BadRequestException("Only an APPROVED claim can complete handover");
        }
        if (claim.getItem().getStatus() != ItemStatus.OPEN) {
            throw new BadRequestException("Item must be OPEN to complete handover");
        }

        Instant now = Instant.now();
        if (!StringUtils.hasText(claim.getHandoverCodeHash())
                || claim.getHandoverCodeExpiresAt() == null
                || !claim.getHandoverCodeExpiresAt().isAfter(now)) {
            throw new BadRequestException("Handover code has expired. Ask the claimant to generate a new code");
        }

        if (!passwordEncoder.matches(request.getHandoverCode().trim(), claim.getHandoverCodeHash())) {
            throw new BadRequestException("Invalid 6-digit handover code");
        }

        claim.setStatus(ClaimStatus.COMPLETED);
        claim.setHandoverConfirmedAt(now);
        claim.setHandoverCodeHash(null);

        Item foundItem = claim.getItem();
        foundItem.setStatus(ItemStatus.RESOLVED);
        itemRepository.save(foundItem);

        Item lostItem = claim.getLostItem();
        if (lostItem != null && lostItem.getStatus() == ItemStatus.OPEN) {
            lostItem.setStatus(ItemStatus.RESOLVED);
            itemRepository.save(lostItem);
        }

        Claim saved = claimRepository.save(claim);
        ClaimDetailResponseDTO response = buildDetailDTO(saved, currentUserId, isAdmin);

        User reviewerRef = userRepository.getReferenceById(currentUserId);
        claimRepository.rejectCompetingPendingClaims(
                foundItem.getId(),
                saved.getId(),
                ClaimStatus.PENDING,
                ClaimStatus.REJECTED,
                reviewerRef,
                now,
                AUTO_REJECT_NOTE
        );

        return response;
    }

    @Override
    @Transactional
    public ClaimDetailResponseDTO withdrawClaim(Long claimId, Long currentUserId) {
        Claim claim = claimRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        if (currentUserId == null || !claim.getClaimant().getId().equals(currentUserId)) {
            throw new ForbiddenException("Only the claimant can withdraw this claim");
        }
        if (claim.getStatus() != ClaimStatus.PENDING && claim.getStatus() != ClaimStatus.APPROVED) {
            throw new BadRequestException("Only a PENDING or APPROVED claim can be withdrawn");
        }

        claim.setStatus(ClaimStatus.WITHDRAWN);
        claim.setHandoverCodeHash(null);
        claim.setHandoverCodeExpiresAt(null);

        Claim saved = claimRepository.save(claim);
        return buildDetailDTO(saved, currentUserId, false);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminClaimsPageResponseDTO getAdminClaimsPage(
            int page,
            int size,
            ClaimStatus status,
            String query
    ) {
        Pageable pageable = buildPageable(page, size);
        Specification<Claim> spec = ClaimSpecifications.withFilters(null, null, status, query);
        Page<Claim> claimPage = claimRepository.findAll(spec, pageable);

        return AdminClaimsPageResponseDTO.builder()
                .page(toPagedSummaryResponse(claimPage))
                .totalCount(claimRepository.count())
                .pendingCount(claimRepository.countByStatus(ClaimStatus.PENDING))
                .approvedCount(claimRepository.countByStatus(ClaimStatus.APPROVED))
                .completedCount(claimRepository.countByStatus(ClaimStatus.COMPLETED))
                .build();
    }

    private void assertPartyAccess(Claim claim, Long currentUserId, boolean isAdmin) {
        boolean isClaimant = currentUserId != null && claim.getClaimant().getId().equals(currentUserId);
        boolean isFinder = currentUserId != null && claim.getItem().getUser().getId().equals(currentUserId);
        if (!isClaimant && !isFinder && !isAdmin) {
            throw new ForbiddenException("You do not have permission to view this claim");
        }
    }

    private ClaimDetailResponseDTO buildDetailDTO(Claim claim, Long currentUserId, boolean isAdmin) {
        List<ClaimAttachmentResponseDTO> attachments = claimAttachmentRepository
                .findByClaimIdOrderByCreatedAtAsc(claim.getId())
                .stream()
                .map(claimMapper::toAttachmentResponseDTO)
                .toList();

        Set<Long> itemIds = new HashSet<>();
        itemIds.add(claim.getItem().getId());
        if (claim.getLostItem() != null) {
            itemIds.add(claim.getLostItem().getId());
        }
        Map<Long, String> thumbnails = loadThumbnailsByItemId(itemIds);

        ClaimItemPreviewDTO itemPreview = claimMapper.toItemPreviewDTO(
                claim.getItem(),
                thumbnails.get(claim.getItem().getId())
        );
        ClaimItemPreviewDTO lostItemPreview = claim.getLostItem() != null
                ? claimMapper.toItemPreviewDTO(
                claim.getLostItem(),
                thumbnails.get(claim.getLostItem().getId())
        )
                : null;

        boolean hasActiveCode = claim.getStatus() == ClaimStatus.APPROVED
                && StringUtils.hasText(claim.getHandoverCodeHash())
                && claim.getHandoverCodeExpiresAt() != null
                && claim.getHandoverCodeExpiresAt().isAfter(Instant.now());

        boolean isClaimant = currentUserId != null && claim.getClaimant().getId().equals(currentUserId);
        boolean isFinder = currentUserId != null && claim.getItem().getUser().getId().equals(currentUserId);

        return claimMapper.toDetailDTO(
                claim,
                itemPreview,
                lostItemPreview,
                attachments,
                hasActiveCode,
                isClaimant,
                isFinder
        );
    }

    private PagedResponse<ClaimSummaryResponseDTO> toPagedSummaryResponse(Page<Claim> claimPage) {
        List<Claim> claims = claimPage.getContent();
        if (claims.isEmpty()) {
            return PagedResponse.<ClaimSummaryResponseDTO>builder()
                    .content(Collections.emptyList())
                    .page(claimPage.getNumber())
                    .size(claimPage.getSize())
                    .totalElements(claimPage.getTotalElements())
                    .totalPages(claimPage.getTotalPages())
                    .hasNext(claimPage.hasNext())
                    .hasPrevious(claimPage.hasPrevious())
                    .build();
        }

        List<Long> claimIds = claims.stream().map(Claim::getId).toList();
        Set<Long> itemIds = claims.stream().map(c -> c.getItem().getId()).collect(Collectors.toSet());

        Map<Long, String> thumbnails = loadThumbnailsByItemId(itemIds);
        Map<Long, Long> attachmentCounts = claimAttachmentRepository.findByClaimIdIn(claimIds).stream()
                .collect(Collectors.groupingBy(a -> a.getClaim().getId(), Collectors.counting()));

        List<ClaimSummaryResponseDTO> content = claims.stream()
                .map(claim -> {
                    Item item = claim.getItem();
                    ClaimItemPreviewDTO preview = claimMapper.toItemPreviewDTO(item, thumbnails.get(item.getId()));
                    int count = attachmentCounts.getOrDefault(claim.getId(), 0L).intValue();
                    return claimMapper.toSummaryDTO(claim, preview, count);
                })
                .toList();

        return PagedResponse.<ClaimSummaryResponseDTO>builder()
                .content(content)
                .page(claimPage.getNumber())
                .size(claimPage.getSize())
                .totalElements(claimPage.getTotalElements())
                .totalPages(claimPage.getTotalPages())
                .hasNext(claimPage.hasNext())
                .hasPrevious(claimPage.hasPrevious())
                .build();
    }

    private Map<Long, String> loadThumbnailsByItemId(Set<Long> itemIds) {
        if (itemIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, String> thumbnails = new LinkedHashMap<>();
        List<ItemImage> images = itemImageRepository.findByItemIdInOrderByItemIdAscDisplayOrderAsc(itemIds);
        for (ItemImage img : images) {
            thumbnails.putIfAbsent(img.getItem().getId(), img.getImageUrl());
        }
        return thumbnails;
    }

    private Pageable buildPageable(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private String generateSixDigitCode() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String truncate(String value, int maxLen, String fallback) {
        String source = (value == null || value.isBlank()) ? fallback : value.trim();
        return source.length() > maxLen ? source.substring(0, maxLen) : source;
    }
}
