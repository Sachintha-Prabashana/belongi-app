package com.belongi.api.modules.category.repository;

import com.belongi.api.modules.category.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    long countByIsActive(Boolean isActive);

    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.parent WHERE c.isActive = true ORDER BY c.name ASC")
    List<Category> findAllActiveWithParent();

    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.parent WHERE c.isActive = true AND c.parent IS NULL ORDER BY c.name ASC")
    List<Category> findAllActiveRootWithParent();

    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.parent WHERE c.isActive = true AND c.parent.id = :parentId ORDER BY c.name ASC")
    List<Category> findAllActiveByParentIdWithParent(@Param("parentId") Long parentId);

    @Query(
            value = """
                    SELECT c FROM Category c
                    WHERE c.parent IS NULL
                      AND (
                          (
                              (:hasActiveFilter = false OR c.isActive = :activeValue)
                              AND (:hasQuery = false
                                   OR LOWER(c.name) LIKE :pattern
                                   OR LOWER(COALESCE(c.description, '')) LIKE :pattern)
                          )
                          OR (
                              :rootOnly = false
                              AND EXISTS (
                                  SELECT sub.id FROM Category sub
                                  WHERE sub.parent = c
                                    AND (:hasActiveFilter = false OR sub.isActive = :activeValue)
                                    AND (:hasQuery = false
                                         OR LOWER(sub.name) LIKE :pattern
                                         OR LOWER(COALESCE(sub.description, '')) LIKE :pattern)
                              )
                          )
                      )
                    ORDER BY LOWER(c.name) ASC, c.id ASC
                    """,
            countQuery = """
                    SELECT COUNT(c) FROM Category c
                    WHERE c.parent IS NULL
                      AND (
                          (
                              (:hasActiveFilter = false OR c.isActive = :activeValue)
                              AND (:hasQuery = false
                                   OR LOWER(c.name) LIKE :pattern
                                   OR LOWER(COALESCE(c.description, '')) LIKE :pattern)
                          )
                          OR (
                              :rootOnly = false
                              AND EXISTS (
                                  SELECT sub.id FROM Category sub
                                  WHERE sub.parent = c
                                    AND (:hasActiveFilter = false OR sub.isActive = :activeValue)
                                    AND (:hasQuery = false
                                         OR LOWER(sub.name) LIKE :pattern
                                         OR LOWER(COALESCE(sub.description, '')) LIKE :pattern)
                              )
                          )
                      )
                    """
    )
    Page<Category> findAdminRootCategoriesPage(
            @Param("hasActiveFilter") boolean hasActiveFilter,
            @Param("activeValue") boolean activeValue,
            @Param("rootOnly") boolean rootOnly,
            @Param("hasQuery") boolean hasQuery,
            @Param("pattern") String pattern,
            Pageable pageable
    );

    @Query("""
            SELECT c FROM Category c
            JOIN FETCH c.parent p
            WHERE p.id IN :parentIds
            ORDER BY LOWER(c.name) ASC, c.id ASC
            """)
    List<Category> findAllByParentIdsWithParent(@Param("parentIds") List<Long> parentIds);

    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.parent WHERE c.id = :id")
    Optional<Category> findByIdWithParent(@Param("id") Long id);

    @Query("SELECT c.id FROM Category c WHERE c.parent.id = :parentId")
    List<Long> findIdsByParentId(@Param("parentId") Long parentId);
}
