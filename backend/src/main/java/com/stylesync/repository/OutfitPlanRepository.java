package com.stylesync.repository;

import com.stylesync.entity.OutfitPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OutfitPlanRepository extends JpaRepository<OutfitPlan, Long> {
    List<OutfitPlan> findByUserIdOrderByPlanDateAsc(Long userId);
    List<OutfitPlan> findByUserIdAndPlanDateBetweenOrderByPlanDateAsc(Long userId, LocalDate start, LocalDate end);
    List<OutfitPlan> findByUserIdAndDayOfWeekIgnoreCaseOrderByPlanDateAsc(Long userId, String dayOfWeek);
    Optional<OutfitPlan> findByIdAndUserId(Long id, Long userId);
    Optional<OutfitPlan> findByUserIdAndPlanDate(Long userId, LocalDate planDate);
    long countByUserId(Long userId);
    void deleteByOutfitId(Long outfitId);
}
