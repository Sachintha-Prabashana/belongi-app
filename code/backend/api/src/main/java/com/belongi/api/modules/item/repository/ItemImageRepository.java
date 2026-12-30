package com.belongi.api.modules.item.repository;

import com.belongi.api.modules.item.entity.ItemImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ItemImageRepository extends JpaRepository<ItemImage, Long> {
    List<ItemImage> findByItemIdOrderByDisplayOrderAsc(Long itemId);
    List<ItemImage> findByItemIdInOrderByItemIdAscDisplayOrderAsc(Collection<Long> itemIds);
    long countByItemId(Long itemId);
    Optional<ItemImage> findByIdAndItemId(Long id, Long itemId);
}
