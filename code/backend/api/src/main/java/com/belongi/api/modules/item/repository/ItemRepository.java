package com.belongi.api.modules.item.repository;

import com.belongi.api.modules.item.entity.Item;
import com.belongi.api.modules.item.entity.ItemStatus;
import com.belongi.api.modules.item.entity.ItemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    boolean existsByCategoryId(Long categoryId);

    long countByItemTypeAndStatus(ItemType itemType, ItemStatus status);

    long countByStatus(ItemStatus status);

    long countByUserIdAndStatusNot(Long userId, ItemStatus excludedStatus);

    long countByUserIdAndStatus(Long userId, ItemStatus status);

    @Query("""
            SELECT i FROM Item i
            JOIN FETCH i.user u
            JOIN FETCH i.category c
            LEFT JOIN FETCH c.parent p
            WHERE i.id = :id
            """)
    Optional<Item> findByIdWithDetails(@Param("id") Long id);
}
