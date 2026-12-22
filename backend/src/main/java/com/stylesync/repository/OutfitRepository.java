package com.stylesync.repository;

import com.stylesync.entity.Outfit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OutfitRepository extends JpaRepository<Outfit, Long> {
    List<Outfit> findAllByOrderByCreatedAtDesc();
    List<Outfit> findByStatusOrderByMatchScoreDescCreatedAtDesc(String status);
    List<Outfit> findByFeaturedTrueAndStatusOrderByCreatedAtDesc(String status);
    long countByFeaturedTrue();

    @Query("SELECT o FROM Outfit o WHERE " +
           "(:status IS NULL OR LOWER(o.status) = LOWER(:status)) " +
           "AND (:occasion IS NULL OR LOWER(o.occasion) = LOWER(:occasion)) " +
           "AND (:style IS NULL OR LOWER(o.style) = LOWER(:style)) " +
           "AND (:season IS NULL OR LOWER(o.season) = LOWER(:season) OR LOWER(o.season) = 'all season') " +
           "AND (:search IS NULL OR LOWER(o.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(o.style) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(o.occasion) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(COALESCE(o.itemsList, '')) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY o.matchScore DESC, o.createdAt DESC")
    List<Outfit> filterOutfits(
            @Param("status") String status,
            @Param("occasion") String occasion,
            @Param("style") String style,
            @Param("season") String season,
            @Param("search") String search
    );

    @Query("SELECT o.occasion, COUNT(o) FROM Outfit o GROUP BY o.occasion")
    List<Object[]> countGroupedByOccasion();

    @Query("SELECT o.style, COUNT(o) FROM Outfit o GROUP BY o.style")
    List<Object[]> countGroupedByStyle();
}
