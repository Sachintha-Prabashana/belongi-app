package com.belongi.api.modules.claim.mapper;

import com.belongi.api.modules.claim.dto.response.ClaimAttachmentResponseDTO;
import com.belongi.api.modules.claim.dto.response.ClaimDetailResponseDTO;
import com.belongi.api.modules.claim.dto.response.ClaimItemPreviewDTO;
import com.belongi.api.modules.claim.dto.response.ClaimSummaryResponseDTO;
import com.belongi.api.modules.claim.entity.Claim;
import com.belongi.api.modules.claim.entity.ClaimAttachment;
import com.belongi.api.modules.claim.entity.ClaimStatus;
import com.belongi.api.modules.claim.entity.OwnershipProofType;
import com.belongi.api.modules.item.entity.Item;
import com.belongi.api.modules.item.entity.ItemStatus;
import com.belongi.api.modules.item.entity.ItemType;
import com.belongi.api.modules.user.entity.User;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ClaimMapperTest {

    private final ClaimMapper mapper = new ClaimMapperImpl();
    private final ObjectMapper objectMapper = JsonMapper.builder().build();

    @Test
    void toSummaryDTO_withAndWithoutLostItem_mapsAllFieldsSafely() {
        User finder = buildUser(10L, "Kasun Silva");
        User claimant = buildUser(20L, "Sachintha");
        Item foundItem = buildItem(100L, "Black Leather Wallet", ItemType.FOUND, finder);
        Item lostItem = buildItem(200L, "Lost Wallet", ItemType.LOST, claimant);

        Claim claim = new Claim();
        claim.setId(500L);
        claim.setItem(foundItem);
        claim.setLostItem(lostItem);
        claim.setClaimant(claimant);
        claim.setStatus(ClaimStatus.PENDING);
        claim.setDescription("Dropped near fountain");
        claim.setIdentifyingDetails("2 cm scratch near fold");
        claim.setReviewNote("Matches photo");
        claim.setOwnershipProofType(OwnershipProofType.ORIGINAL_PHOTO);
        claim.setCreatedAt(Instant.parse("2026-12-30T10:00:00Z"));
        claim.setUpdatedAt(Instant.parse("2026-12-30T10:00:00Z"));

        ClaimItemPreviewDTO preview = mapper.toItemPreviewDTO(foundItem, "https://cdn.belongi.com/wallet.jpg");
        ClaimSummaryResponseDTO summary = mapper.toSummaryDTO(claim, preview, 2);

        assertThat(summary.getId()).isEqualTo(500L);
        assertThat(summary.getStatus()).isEqualTo(ClaimStatus.PENDING);
        assertThat(summary.getDescription()).isEqualTo("Dropped near fountain");
        assertThat(summary.getIdentifyingDetails()).isEqualTo("2 cm scratch near fold");
        assertThat(summary.getReviewNote()).isEqualTo("Matches photo");
        assertThat(summary.getLostItemId()).isEqualTo(200L);
        assertThat(summary.getAttachmentCount()).isEqualTo(2);
        assertThat(summary.getItem().getId()).isEqualTo(100L);
        assertThat(summary.getItem().getThumbnailUrl()).isEqualTo("https://cdn.belongi.com/wallet.jpg");
        assertThat(summary.getClaimant().getFullName()).isEqualTo("Sachintha");

        // Null lostItem case + null claim guard
        claim.setLostItem(null);
        ClaimSummaryResponseDTO withoutLost = mapper.toSummaryDTO(claim, preview, 0);
        assertThat(withoutLost.getLostItemId()).isNull();

        ClaimSummaryResponseDTO nullClaimWithPreview = mapper.toSummaryDTO(null, preview, 0);
        assertThat(nullClaimWithPreview.getLostItemId()).isNull();
    }

    @Test
    void toDetailDTO_andJacksonSerialization_emitsExactIsClaimantAndIsFinderKeysWithoutDuplicates() throws Exception {
        User finder = buildUser(10L, "Kasun Silva");
        User claimant = buildUser(20L, "Sachintha");
        Item foundItem = buildItem(100L, "Black Leather Wallet", ItemType.FOUND, finder);

        Claim claim = new Claim();
        claim.setId(501L);
        claim.setItem(foundItem);
        claim.setClaimant(claimant);
        claim.setDescription("Lost near Colombo 07");
        claim.setLostLocation("Colombo 07");
        claim.setLostDate(LocalDate.of(2026, 12, 28));
        claim.setIdentifyingDetails("Blue university sticker inside");
        claim.setOwnershipProofType(OwnershipProofType.RECEIPT);
        claim.setStatus(ClaimStatus.APPROVED);
        claim.setReviewedBy(finder);
        claim.setReviewedAt(Instant.parse("2026-12-30T11:00:00Z"));
        claim.setReviewNote("Verified photo");

        ClaimAttachment att = new ClaimAttachment();
        att.setId(1L);
        att.setFileUrl("https://cdn.belongi.com/proof.jpg");
        att.setFileType("image/jpeg");
        att.setFileName("proof.jpg");
        att.setCreatedAt(Instant.parse("2026-12-30T10:05:00Z"));

        ClaimItemPreviewDTO itemPreview = mapper.toItemPreviewDTO(foundItem, "https://cdn.belongi.com/wallet.jpg");
        List<ClaimAttachmentResponseDTO> attachments = List.of(mapper.toAttachmentResponseDTO(att));

        ClaimDetailResponseDTO detail = mapper.toDetailDTO(
                claim,
                itemPreview,
                null,
                attachments,
                true,
                true,
                false
        );

        assertThat(detail.getId()).isEqualTo(501L);
        assertThat(detail.getStatus()).isEqualTo(ClaimStatus.APPROVED);
        assertThat(detail.getFinder().getFullName()).isEqualTo("Kasun Silva");
        assertThat(detail.getClaimant().getFullName()).isEqualTo("Sachintha");
        assertThat(detail.isHasActiveHandoverCode()).isTrue();
        assertThat(detail.isViewerIsClaimant()).isTrue();
        assertThat(detail.isViewerIsFinder()).isFalse();

        String json = objectMapper.writeValueAsString(detail);
        JsonNode root = objectMapper.readTree(json);

        assertThat(root.has("isClaimant")).isTrue();
        assertThat(root.get("isClaimant").asBoolean()).isTrue();
        assertThat(root.has("isFinder")).isTrue();
        assertThat(root.get("isFinder").asBoolean()).isFalse();
        assertThat(root.has("viewerIsClaimant")).isFalse();
        assertThat(root.has("viewerIsFinder")).isFalse();
    }

    private User buildUser(Long id, String fullName) {
        User user = new User();
        user.setId(id);
        user.setFullName(fullName);
        return user;
    }

    private Item buildItem(Long id, String title, ItemType type, User owner) {
        Item item = new Item();
        item.setId(id);
        item.setTitle(title);
        item.setItemType(type);
        item.setStatus(ItemStatus.OPEN);
        item.setCity("Colombo");
        item.setUser(owner);
        return item;
    }
}
