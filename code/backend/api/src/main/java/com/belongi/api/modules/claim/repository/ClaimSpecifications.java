package com.belongi.api.modules.claim.repository;

import com.belongi.api.modules.claim.entity.Claim;
import com.belongi.api.modules.claim.entity.ClaimStatus;
import com.belongi.api.modules.item.entity.Item;
import com.belongi.api.modules.user.entity.User;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ClaimSpecifications {

    private ClaimSpecifications() {
    }

    @SuppressWarnings("unchecked")
    public static Specification<Claim> withFilters(
            Long claimantId,
            Long itemId,
            ClaimStatus status,
            String query
    ) {
        return (root, cq, cb) -> {
            boolean isCountQuery = cq != null
                    && (cq.getResultType() == Long.class || cq.getResultType() == long.class);

            Join<Claim, Item> itemJoin;
            Join<Claim, User> claimantJoin;
            if (!isCountQuery) {
                itemJoin = (Join<Claim, Item>) (Object) root.fetch("item", JoinType.LEFT);
                claimantJoin = (Join<Claim, User>) (Object) root.fetch("claimant", JoinType.LEFT);
                root.fetch("lostItem", JoinType.LEFT);
            } else {
                itemJoin = root.join("item", JoinType.LEFT);
                claimantJoin = root.join("claimant", JoinType.LEFT);
            }

            List<Predicate> predicates = new ArrayList<>();

            if (claimantId != null) {
                predicates.add(cb.equal(claimantJoin.get("id"), claimantId));
            }
            if (itemId != null) {
                predicates.add(cb.equal(itemJoin.get("id"), itemId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(itemJoin.get("title")), pattern),
                        cb.like(cb.lower(claimantJoin.get("fullName")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
