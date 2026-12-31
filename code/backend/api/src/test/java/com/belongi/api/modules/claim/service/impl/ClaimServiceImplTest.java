package com.belongi.api.modules.claim.service.impl;

import com.belongi.api.common.exception.BadRequestException;
import com.belongi.api.common.exception.ConflictException;
import com.belongi.api.common.exception.ForbiddenException;
import com.belongi.api.modules.claim.dto.request.CreateClaimReqDTO;
import com.belongi.api.modules.claim.dto.request.ReviewClaimReqDTO;
import com.belongi.api.modules.claim.dto.request.VerifyHandoverReqDTO;
import com.belongi.api.modules.claim.dto.response.ClaimDetailResponseDTO;
import com.belongi.api.modules.claim.dto.response.ClaimItemPreviewDTO;
import com.belongi.api.modules.claim.dto.response.HandoverCodeResponseDTO;
import com.belongi.api.modules.claim.entity.Claim;
import com.belongi.api.modules.claim.entity.ClaimStatus;
import com.belongi.api.modules.claim.entity.OwnershipProofType;
import com.belongi.api.modules.claim.mapper.ClaimMapper;
import com.belongi.api.modules.claim.repository.ClaimAttachmentRepository;
import com.belongi.api.modules.claim.repository.ClaimRepository;
import com.belongi.api.modules.item.entity.Item;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimServiceImplTest {

    @Mock
    private ClaimRepository claimRepository;
    @Mock
    private ClaimAttachmentRepository claimAttachmentRepository;
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private ItemImageRepository itemImageRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ClaimMapper claimMapper;
    @Mock
    private MediaStorageService mediaStorageService;
    @Mock
    private R2StorageProperties r2StorageProperties;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ClaimServiceImpl claimService;

    private User finder;
    private User claimant;
    private Item foundItem;
    private Item lostItem;
    private Claim pendingClaim;

    @BeforeEach
    void setUp() {
        finder = new User();
        finder.setId(10L);
        finder.setFullName("Kasun Silva");

        claimant = new User();
        claimant.setId(20L);
        claimant.setFullName("Sachintha");

        foundItem = new Item();
        foundItem.setId(100L);
        foundItem.setUser(finder);
        foundItem.setTitle("Black leather wallet");
        foundItem.setItemType(ItemType.FOUND);
        foundItem.setStatus(ItemStatus.OPEN);

        lostItem = new Item();
        lostItem.setId(200L);
        lostItem.setUser(claimant);
        lostItem.setTitle("My lost wallet");
        lostItem.setItemType(ItemType.LOST);
        lostItem.setStatus(ItemStatus.OPEN);

        pendingClaim = new Claim();
        pendingClaim.setId(500L);
        pendingClaim.setItem(foundItem);
        pendingClaim.setLostItem(lostItem);
        pendingClaim.setClaimant(claimant);
        pendingClaim.setDescription("Lost near library");
        pendingClaim.setIdentifyingDetails("Blue sticker inside");
        pendingClaim.setStatus(ClaimStatus.PENDING);
    }

    @Test
    void createClaim_validOpenFoundItem_savesPendingClaim() {
        CreateClaimReqDTO req = new CreateClaimReqDTO();
        req.setItemId(100L);
        req.setLostItemId(200L);
        req.setDescription("  This is my wallet  ");
        req.setIdentifyingDetails("  Blue sticker inside  ");
        req.setOwnershipProofType(OwnershipProofType.ORIGINAL_PHOTO);

        when(userRepository.findById(20L)).thenReturn(Optional.of(claimant));
        when(itemRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(foundItem));
        when(claimRepository.existsByItemIdAndClaimantIdAndStatusIn(eq(100L), eq(20L), anyCollection()))
                .thenReturn(false);
        when(itemRepository.findByIdWithDetails(200L)).thenReturn(Optional.of(lostItem));
        when(claimRepository.save(any(Claim.class))).thenAnswer(inv -> {
            Claim c = inv.getArgument(0);
            c.setId(500L);
            return c;
        });
        stubDetailMapping(ClaimStatus.PENDING, true, false);

        ClaimDetailResponseDTO result = claimService.createClaim(20L, req);

        assertThat(result.getStatus()).isEqualTo(ClaimStatus.PENDING);
        assertThat(result.isViewerIsClaimant()).isTrue();
    }

    @Test
    void createClaim_onLostOrClosedItem_throwsBadRequest() {
        foundItem.setItemType(ItemType.LOST);
        CreateClaimReqDTO req = new CreateClaimReqDTO();
        req.setItemId(100L);

        when(userRepository.findById(20L)).thenReturn(Optional.of(claimant));
        when(itemRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(foundItem));

        assertThatThrownBy(() -> claimService.createClaim(20L, req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("FOUND");

        foundItem.setItemType(ItemType.FOUND);
        foundItem.setStatus(ItemStatus.CLOSED);
        assertThatThrownBy(() -> claimService.createClaim(20L, req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("open");
    }

    @Test
    void createClaim_ownItem_throwsBadRequest() {
        CreateClaimReqDTO req = new CreateClaimReqDTO();
        req.setItemId(100L);

        when(userRepository.findById(10L)).thenReturn(Optional.of(finder));
        when(itemRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(foundItem));

        assertThatThrownBy(() -> claimService.createClaim(10L, req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("own item");
    }

    @Test
    void createClaim_duplicateActiveClaim_throwsConflict() {
        CreateClaimReqDTO req = new CreateClaimReqDTO();
        req.setItemId(100L);

        when(userRepository.findById(20L)).thenReturn(Optional.of(claimant));
        when(itemRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(foundItem));
        when(claimRepository.existsByItemIdAndClaimantIdAndStatusIn(eq(100L), eq(20L), anyCollection()))
                .thenReturn(true);

        assertThatThrownBy(() -> claimService.createClaim(20L, req))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void createClaim_withForeignLostItem_throwsForbidden() {
        lostItem.setUser(finder);
        CreateClaimReqDTO req = new CreateClaimReqDTO();
        req.setItemId(100L);
        req.setLostItemId(200L);

        when(userRepository.findById(20L)).thenReturn(Optional.of(claimant));
        when(itemRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(foundItem));
        when(claimRepository.existsByItemIdAndClaimantIdAndStatusIn(eq(100L), eq(20L), anyCollection()))
                .thenReturn(false);
        when(itemRepository.findByIdWithDetails(200L)).thenReturn(Optional.of(lostItem));

        assertThatThrownBy(() -> claimService.createClaim(20L, req))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void uploadAttachments_exceedsMax4_throwsBadRequestBeforeCallingR2() {
        List<MultipartFile> files = List.of(
                new MockMultipartFile("files", "a.jpg", "image/jpeg", new byte[]{1}),
                new MockMultipartFile("files", "b.jpg", "image/jpeg", new byte[]{2})
        );

        when(claimRepository.findByIdWithDetails(500L)).thenReturn(Optional.of(pendingClaim));
        when(claimAttachmentRepository.countByClaimId(500L)).thenReturn(3L);
        when(r2StorageProperties.getMaxItemImages()).thenReturn(4);

        assertThatThrownBy(() -> claimService.uploadAttachments(500L, 20L, files))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("1 more attachment");

        verifyNoInteractions(mediaStorageService);
    }

    @Test
    void uploadAttachments_dbFailureAfterR2Upload_rollsBackUploadedKeys() {
        List<MultipartFile> files = List.of(
                new MockMultipartFile("files", "proof.jpg", "image/jpeg", new byte[]{1})
        );
        UploadedMedia uploaded = UploadedMedia.builder()
                .url("https://cdn.example.com/belongi/claims/proof.jpg")
                .storageKey("belongi/claims/proof.jpg")
                .contentType("image/jpeg")
                .bytes(1L)
                .build();

        when(claimRepository.findByIdWithDetails(500L)).thenReturn(Optional.of(pendingClaim));
        when(claimAttachmentRepository.countByClaimId(500L)).thenReturn(0L);
        when(r2StorageProperties.getMaxItemImages()).thenReturn(4);
        when(mediaStorageService.uploadImages(files, MediaFolder.CLAIMS, 4)).thenReturn(List.of(uploaded));
        when(claimAttachmentRepository.saveAll(anyList())).thenThrow(new RuntimeException("DB fail"));

        assertThatThrownBy(() -> claimService.uploadAttachments(500L, 20L, files))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("DB fail");

        verify(mediaStorageService).deleteMediaBatch(List.of("belongi/claims/proof.jpg"));
    }

    @Test
    void getClaimById_unrelatedUser_throwsForbidden() {
        when(claimRepository.findByIdWithDetails(500L)).thenReturn(Optional.of(pendingClaim));

        assertThatThrownBy(() -> claimService.getClaimById(500L, 999L, false))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void reviewClaim_approve_generatesHashedOtpWith24hExpiry() {
        ReviewClaimReqDTO req = new ReviewClaimReqDTO();
        req.setDecision(ClaimStatus.APPROVED);
        req.setReviewNote("Matches my photo");

        when(claimRepository.findByIdWithDetails(500L)).thenReturn(Optional.of(pendingClaim));
        when(userRepository.findById(10L)).thenReturn(Optional.of(finder));
        when(claimRepository.existsByItemIdAndStatusAndIdNot(100L, ClaimStatus.APPROVED, 500L))
                .thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed-otp");
        when(claimRepository.save(pendingClaim)).thenReturn(pendingClaim);
        stubDetailMapping(ClaimStatus.APPROVED, false, true);

        claimService.reviewClaim(500L, 10L, false, req);

        assertThat(pendingClaim.getStatus()).isEqualTo(ClaimStatus.APPROVED);
        assertThat(pendingClaim.getHandoverCodeHash()).isEqualTo("hashed-otp");
        assertThat(pendingClaim.getHandoverCodeExpiresAt()).isAfter(Instant.now());
        verify(passwordEncoder).encode(matches("^\\d{6}$"));
    }

    @Test
    void reviewClaim_approveWhenAnotherApprovedClaimExists_throwsConflict() {
        ReviewClaimReqDTO req = new ReviewClaimReqDTO();
        req.setDecision(ClaimStatus.APPROVED);

        when(claimRepository.findByIdWithDetails(500L)).thenReturn(Optional.of(pendingClaim));
        when(userRepository.findById(10L)).thenReturn(Optional.of(finder));
        when(claimRepository.existsByItemIdAndStatusAndIdNot(100L, ClaimStatus.APPROVED, 500L))
                .thenReturn(true);

        assertThatThrownBy(() -> claimService.reviewClaim(500L, 10L, false, req))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void generateHandoverCode_claimantOnly_returns6DigitCodeAndStoresHash() {
        pendingClaim.setStatus(ClaimStatus.APPROVED);
        when(claimRepository.findByIdWithDetails(500L)).thenReturn(Optional.of(pendingClaim));
        when(passwordEncoder.encode(anyString())).thenReturn("new-hash");

        // Finder cannot generate the code
        assertThatThrownBy(() -> claimService.generateHandoverCode(500L, 10L))
                .isInstanceOf(ForbiddenException.class);

        HandoverCodeResponseDTO response = claimService.generateHandoverCode(500L, 20L);
        assertThat(response.getHandoverCode()).matches("^\\d{6}$");
        assertThat(response.getExpiresAt()).isAfter(Instant.now());
        assertThat(pendingClaim.getHandoverCodeHash()).isEqualTo("new-hash");
    }

    @Test
    void verifyHandover_validCode_completesClaimResolvesItemsAndRejectsCompetingClaims() {
        pendingClaim.setStatus(ClaimStatus.APPROVED);
        pendingClaim.setHandoverCodeHash("hashed-482915");
        pendingClaim.setHandoverCodeExpiresAt(Instant.now().plus(Duration.ofHours(2)));

        VerifyHandoverReqDTO req = new VerifyHandoverReqDTO();
        req.setHandoverCode("482915");

        when(claimRepository.findByIdWithDetails(500L)).thenReturn(Optional.of(pendingClaim));
        when(passwordEncoder.matches("482915", "hashed-482915")).thenReturn(true);
        when(claimRepository.save(pendingClaim)).thenReturn(pendingClaim);
        when(userRepository.getReferenceById(10L)).thenReturn(finder);
        stubDetailMapping(ClaimStatus.COMPLETED, false, true);

        claimService.verifyHandover(500L, 10L, false, req);

        assertThat(pendingClaim.getStatus()).isEqualTo(ClaimStatus.COMPLETED);
        assertThat(pendingClaim.getHandoverCodeHash()).isNull();
        assertThat(pendingClaim.getHandoverConfirmedAt()).isNotNull();
        assertThat(foundItem.getStatus()).isEqualTo(ItemStatus.RESOLVED);
        assertThat(lostItem.getStatus()).isEqualTo(ItemStatus.RESOLVED);
        verify(claimRepository).rejectCompetingPendingClaims(
                eq(100L),
                eq(500L),
                eq(ClaimStatus.PENDING),
                eq(ClaimStatus.REJECTED),
                eq(finder),
                any(Instant.class),
                anyString()
        );
    }

    @Test
    void verifyHandover_wrongOrExpiredCode_throwsBadRequest() {
        pendingClaim.setStatus(ClaimStatus.APPROVED);
        pendingClaim.setHandoverCodeHash("hashed-482915");
        pendingClaim.setHandoverCodeExpiresAt(Instant.now().minusSeconds(10));

        VerifyHandoverReqDTO req = new VerifyHandoverReqDTO();
        req.setHandoverCode("482915");

        when(claimRepository.findByIdWithDetails(500L)).thenReturn(Optional.of(pendingClaim));

        assertThatThrownBy(() -> claimService.verifyHandover(500L, 10L, false, req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("expired");

        pendingClaim.setHandoverCodeExpiresAt(Instant.now().plus(Duration.ofHours(1)));
        when(passwordEncoder.matches("482915", "hashed-482915")).thenReturn(false);

        assertThatThrownBy(() -> claimService.verifyHandover(500L, 10L, false, req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Invalid");
    }

    @Test
    void withdrawClaim_claimantOnly_setsWithdrawnAndClearsOtp() {
        pendingClaim.setStatus(ClaimStatus.APPROVED);
        pendingClaim.setHandoverCodeHash("hashed");
        pendingClaim.setHandoverCodeExpiresAt(Instant.now().plus(Duration.ofHours(1)));

        when(claimRepository.findByIdWithDetails(500L)).thenReturn(Optional.of(pendingClaim));

        assertThatThrownBy(() -> claimService.withdrawClaim(500L, 10L))
                .isInstanceOf(ForbiddenException.class);

        when(claimRepository.save(pendingClaim)).thenReturn(pendingClaim);
        stubDetailMapping(ClaimStatus.WITHDRAWN, true, false);

        claimService.withdrawClaim(500L, 20L);

        assertThat(pendingClaim.getStatus()).isEqualTo(ClaimStatus.WITHDRAWN);
        assertThat(pendingClaim.getHandoverCodeHash()).isNull();
        assertThat(pendingClaim.getHandoverCodeExpiresAt()).isNull();
    }

    private void stubDetailMapping(ClaimStatus status, boolean isClaimant, boolean isFinder) {
        when(claimAttachmentRepository.findByClaimIdOrderByCreatedAtAsc(anyLong())).thenReturn(List.of());
        when(itemImageRepository.findByItemIdInOrderByItemIdAscDisplayOrderAsc(anyCollection()))
                .thenReturn(List.of());
        when(claimMapper.toItemPreviewDTO(any(Item.class), any()))
                .thenReturn(ClaimItemPreviewDTO.builder().id(100L).build());
        when(claimMapper.toDetailDTO(any(), any(), any(), anyList(), anyBoolean(), eq(isClaimant), eq(isFinder)))
                .thenReturn(ClaimDetailResponseDTO.builder()
                        .id(500L)
                        .status(status)
                        .viewerIsClaimant(isClaimant)
                        .viewerIsFinder(isFinder)
                        .build());
    }
}
