package com.stylesync.repository;

import com.stylesync.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Favorite> findByUserIdAndOutfitId(Long userId, Long outfitId);
    boolean existsByUserIdAndOutfitId(Long userId, Long outfitId);
    long countByUserId(Long userId);
    void deleteByUserIdAndOutfitId(Long userId, Long outfitId);
    void deleteByOutfitId(Long outfitId);
}
