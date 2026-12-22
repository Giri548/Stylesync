package com.stylesync.repository;

import com.stylesync.entity.OutfitRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OutfitRecommendationRepository extends JpaRepository<OutfitRecommendation, Long> {
    List<OutfitRecommendation> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<OutfitRecommendation> findTop20ByOrderByCreatedAtDesc();
    Optional<OutfitRecommendation> findByIdAndUserId(Long id, Long userId);
    void deleteByOutfitId(Long outfitId);
}
