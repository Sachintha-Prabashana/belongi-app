package com.belongi.api.item.repository;

import com.belongi.api.item.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    boolean existsByCategoryId(Long categoryId);
}
