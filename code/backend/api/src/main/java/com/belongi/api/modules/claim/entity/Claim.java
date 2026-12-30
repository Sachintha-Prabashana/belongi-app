package com.belongi.api.modules.claim.entity;

import com.belongi.api.modules.item.entity.Item;
import com.belongi.api.modules.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(
        name = "claims",
        indexes = {
                @Index(name = "idx_claims_item_id", columnList = "item_id"),
                @Index(name = "idx_claims_lost_item_id", columnList = "lost_item_id"),
                @Index(name = "idx_claims_claimant_id", columnList = "claimant_id"),
                @Index(name = "idx_claims_status", columnList = "status")
        }
)
public class Claim {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    // FOUND item being claimed
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    // Claimant's original LOST report (optional)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lost_item_id")
    private Item lostItem;

    // Original owner who submits the claim
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claimant_id", nullable = false)
    private User claimant;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "lost_location", length = 200)
    private String lostLocation;

    @Column(name = "lost_date")
    private LocalDate lostDate;

    @Column(name = "identifying_details", nullable = false, columnDefinition = "TEXT")
    private String identifyingDetails;

    @Enumerated(EnumType.STRING)
    @Column(name = "ownership_proof_type", length = 50)
    private OwnershipProofType ownershipProofType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ClaimStatus status = ClaimStatus.PENDING;

    // Finder or Admin who reviews the claim
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_user_id")
    private User reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "review_note", columnDefinition = "TEXT")
    private String reviewNote;

    // Hashed one-time handover code
    @Column(name = "handover_code_hash", length = 255)
    private String handoverCodeHash;

    @Column(name = "handover_code_expires_at")
    private Instant handoverCodeExpiresAt;

    @Column(name = "handover_confirmed_at")
    private Instant handoverConfirmedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;

        if (status == null) {
            status = ClaimStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}