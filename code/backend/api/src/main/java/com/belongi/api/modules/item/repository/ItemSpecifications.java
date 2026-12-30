package com.belongi.api.modules.item.repository;

import com.belongi.api.modules.item.entity.Item;
import com.belongi.api.modules.item.entity.ItemStatus;
import com.belongi.api.modules.item.entity.ItemType;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public final class ItemSpecifications {

    private ItemSpecifications() {
    }

    public static Specification<Item> withFilters(
            Long userId,
            ItemType type,
            ItemStatus status,
            ItemStatus excludedStatus,
            Collection<Long> categoryIds,
            String city,
            String query
    ) {
        return (root, cq, cb) -> {
            if (cq != null && cq.getResultType() != Long.class && cq.getResultType() != long.class) {
                root.fetch("category", JoinType.LEFT);
            }

            List<Predicate> predicates = new ArrayList<>();

            if (userId != null) {
                predicates.add(cb.equal(root.get("user").get("id"), userId));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("itemType"), type));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (excludedStatus != null) {
                predicates.add(cb.notEqual(root.get("status"), excludedStatus));
            }
            if (categoryIds != null && !categoryIds.isEmpty()) {
                predicates.add(root.get("category").get("id").in(categoryIds));
            }
            if (city != null && !city.isBlank()) {
                String pattern = "%" + city.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.like(cb.lower(root.get("city")), pattern));
            }
            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("locationName")), pattern),
                        cb.like(cb.lower(root.get("city")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
