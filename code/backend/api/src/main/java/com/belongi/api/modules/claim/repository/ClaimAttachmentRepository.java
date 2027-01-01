package com.belongi.api.modules.claim.repository;

import com.belongi.api.modules.claim.entity.ClaimAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClaimAttachmentRepository extends JpaRepository<ClaimAttachment, Long> {

    List<ClaimAttachment> findByClaimIdOrderByCreatedAtAsc(Long claimId);

    List<ClaimAttachment> findByClaimIdIn(Collection<Long> claimIds);

    long countByClaimId(Long claimId);

    Optional<ClaimAttachment> findByIdAndClaimId(Long id, Long claimId);
}
