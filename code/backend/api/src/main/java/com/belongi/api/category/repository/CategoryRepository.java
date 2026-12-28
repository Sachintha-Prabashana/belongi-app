package com.belongi.api.category.repository;

import com.belongi.api.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    boolean existsByParentId(Long parentId);

    boolean existsByParentIdAndIsActiveTrue(Long parentId);

    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.parent WHERE c.isActive = true ORDER BY c.name ASC")
    List<Category> findAllActiveWithParent();

    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.parent WHERE c.isActive = true AND c.parent IS NULL ORDER BY c.name ASC")
    List<Category> findAllActiveRootWithParent();

    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.parent WHERE c.isActive = true AND c.parent.id = :parentId ORDER BY c.name ASC")
    List<Category> findAllActiveByParentIdWithParent(@Param("parentId") Long parentId);

    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.parent ORDER BY c.name ASC")
    List<Category> findAllWithParent();

    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.parent WHERE c.isActive = :isActive ORDER BY c.name ASC")
    List<Category> findAllByIsActiveWithParent(@Param("isActive") Boolean isActive);

    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.parent WHERE c.id = :id")
    Optional<Category> findByIdWithParent(@Param("id") Long id);
}
