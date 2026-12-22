package com.stylesync.repository;

import com.stylesync.entity.WardrobeItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WardrobeItemRepository extends JpaRepository<WardrobeItem, Long> {
    List<WardrobeItem> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<WardrobeItem> findByIdAndUserId(Long id, Long userId);
    long countByUserId(Long userId);
    long countByCategoryId(Long categoryId);

    @Query("SELECT w FROM WardrobeItem w WHERE w.user.id = :userId " +
           "AND (:categoryId IS NULL OR w.category.id = :categoryId) " +
           "AND (:season IS NULL OR LOWER(w.season) = LOWER(:season)) " +
           "AND (:color IS NULL OR LOWER(w.color) = LOWER(:color)) " +
           "AND (:search IS NULL OR LOWER(w.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(COALESCE(w.brand, '')) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(w.color) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY w.createdAt DESC")
    List<WardrobeItem> filterItems(
            @Param("userId") Long userId,
            @Param("categoryId") Long categoryId,
            @Param("season") String season,
            @Param("color") String color,
            @Param("search") String search
    );

    @Query("SELECT w.category.name, COUNT(w) FROM WardrobeItem w GROUP BY w.category.name")
    List<Object[]> countGroupedByCategory();
}
