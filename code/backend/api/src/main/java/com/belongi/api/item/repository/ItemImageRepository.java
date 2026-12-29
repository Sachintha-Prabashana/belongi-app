package com.belongi.api.item.repository;

import com.belongi.api.item.entity.ItemImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemImageRepository extends JpaRepository<ItemImage, Long> {
    List<ItemImage> findByItemIdOrderByDisplayOrderAsc(Long itemId);
    long countByItemId(Long itemId);
    Optional<ItemImage> findByIdAndItemId(Long id, Long itemId);
}
