package com.belongi.api.modules.claim.repository;

import com.belongi.api.modules.claim.entity.Claim;
import com.belongi.api.modules.claim.entity.ClaimStatus;
import com.belongi.api.modules.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long>, JpaSpecificationExecutor<Claim> {

    boolean existsByItemIdAndClaimantIdAndStatusIn(
            Long itemId,
            Long claimantId,
            Collection<ClaimStatus> statuses
    );

    boolean existsByItemIdAndStatusAndIdNot(
            Long itemId,
            ClaimStatus status,
            Long excludedClaimId
    );

    long countByClaimantId(Long claimantId);

    long countByClaimantIdAndStatus(Long claimantId, ClaimStatus status);

    long countByStatus(ClaimStatus status);

    @Query("""
            SELECT c FROM Claim c
            JOIN FETCH c.item i
            JOIN FETCH i.user finder
            JOIN FETCH c.claimant claimant
            LEFT JOIN FETCH c.lostItem li
            LEFT JOIN FETCH c.reviewedBy rb
            WHERE c.id = :id
            """)
    Optional<Claim> findByIdWithDetails(@Param("id") Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Claim c
            SET c.status = :rejectedStatus,
                c.reviewedBy = :reviewer,
                c.reviewedAt = :reviewedAt,
                c.reviewNote = :reviewNote,
                c.updatedAt = :reviewedAt
            WHERE c.item.id = :itemId
              AND c.id <> :winnerClaimId
              AND c.status = :pendingStatus
            """)
    int rejectCompetingPendingClaims(
            @Param("itemId") Long itemId,
            @Param("winnerClaimId") Long winnerClaimId,
            @Param("pendingStatus") ClaimStatus pendingStatus,
            @Param("rejectedStatus") ClaimStatus rejectedStatus,
            @Param("reviewer") User reviewer,
            @Param("reviewedAt") Instant reviewedAt,
            @Param("reviewNote") String reviewNote
    );
}
