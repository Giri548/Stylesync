package com.stylesync.service;

import com.stylesync.dto.planner.OutfitPlanDto;
import com.stylesync.dto.planner.OutfitPlanRequest;
import com.stylesync.entity.Outfit;
import com.stylesync.entity.OutfitPlan;
import com.stylesync.entity.User;
import com.stylesync.exception.ResourceNotFoundException;
import com.stylesync.repository.FavoriteRepository;
import com.stylesync.repository.OutfitPlanRepository;
import com.stylesync.repository.OutfitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class OutfitPlanService {

    private final OutfitPlanRepository planRepository;
    private final OutfitRepository outfitRepository;
    private final FavoriteRepository favoriteRepository;
    private final UserService userService;
    private final OutfitService outfitService;

    public OutfitPlanService(
            OutfitPlanRepository planRepository,
            OutfitRepository outfitRepository,
            FavoriteRepository favoriteRepository,
            UserService userService,
            OutfitService outfitService
    ) {
        this.planRepository = planRepository;
        this.outfitRepository = outfitRepository;
        this.favoriteRepository = favoriteRepository;
        this.userService = userService;
        this.outfitService = outfitService;
    }

    public List<OutfitPlanDto> getPlans(Long userId, LocalDate startDate, LocalDate endDate, String dayOfWeek) {
        List<OutfitPlan> list;
        if (startDate != null && endDate != null) {
            list = planRepository.findByUserIdAndPlanDateBetweenOrderByPlanDateAsc(userId, startDate, endDate);
        } else if (dayOfWeek != null && !dayOfWeek.isBlank()) {
            list = planRepository.findByUserIdAndDayOfWeekIgnoreCaseOrderByPlanDateAsc(userId, dayOfWeek.trim());
        } else {
            list = planRepository.findByUserIdOrderByPlanDateAsc(userId);
        }
        return list.stream().map(p -> toDto(p, userId)).toList();
    }

    public OutfitPlanDto getPlan(Long userId, Long planId) {
        OutfitPlan plan = planRepository.findByIdAndUserId(planId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Outfit plan", "id", planId));
        return toDto(plan, userId);
    }

    @Transactional
    public OutfitPlanDto createOrUpdateByDate(Long userId, OutfitPlanRequest req) {
        User user = userService.getEntity(userId);
        Outfit outfit = outfitService.getEntity(req.getOutfitId());

        OutfitPlan plan = planRepository.findByUserIdAndPlanDate(userId, req.getPlanDate())
                .orElseGet(OutfitPlan::new);

        plan.setUser(user);
        plan.setOutfit(outfit);
        plan.setPlanDate(req.getPlanDate());
        plan.setDayOfWeek(resolveDayName(req.getPlanDate(), req.getDayOfWeek()));
        plan.setOccasion(req.getOccasion() != null ? req.getOccasion() : outfit.getOccasion());
        plan.setNotes(req.getNotes());

        return toDto(planRepository.save(plan), userId);
    }

    @Transactional
    public OutfitPlanDto updatePlan(Long userId, Long planId, OutfitPlanRequest req) {
        OutfitPlan plan = planRepository.findByIdAndUserId(planId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Outfit plan", "id", planId));

        if (req.getOutfitId() != null) {
            plan.setOutfit(outfitService.getEntity(req.getOutfitId()));
        }
        if (req.getPlanDate() != null) {
            plan.setPlanDate(req.getPlanDate());
            plan.setDayOfWeek(resolveDayName(req.getPlanDate(), req.getDayOfWeek()));
        }
        if (req.getOccasion() != null) plan.setOccasion(req.getOccasion());
        if (req.getNotes() != null) plan.setNotes(req.getNotes());

        return toDto(planRepository.save(plan), userId);
    }

    @Transactional
    public void deletePlan(Long userId, Long planId) {
        OutfitPlan plan = planRepository.findByIdAndUserId(planId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Outfit plan", "id", planId));
        planRepository.delete(plan);
    }

    @Transactional
    public List<OutfitPlanDto> autoFillCurrentWeek(Long userId) {
        User user = userService.getEntity(userId);
        List<Outfit> published = outfitRepository.findByStatusOrderByMatchScoreDescCreatedAtDesc("Published");
        if (published.isEmpty()) {
            return List.of();
        }

        LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);
        List<OutfitPlanDto> created = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            if (planRepository.findByUserIdAndPlanDate(userId, date).isPresent()) {
                continue;
            }
            Outfit pick = published.get(i % published.size());
            OutfitPlan plan = new OutfitPlan();
            plan.setUser(user);
            plan.setOutfit(pick);
            plan.setPlanDate(date);
            plan.setDayOfWeek(date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH));
            plan.setOccasion(pick.getOccasion());
            plan.setNotes("Auto-scheduled by StyleSync planner");
            created.add(toDto(planRepository.save(plan), userId));
        }

        return created;
    }

    private OutfitPlanDto toDto(OutfitPlan plan, Long userId) {
        boolean fav = favoriteRepository.existsByUserIdAndOutfitId(userId, plan.getOutfit().getId());
        return OutfitPlanDto.fromEntity(plan, fav);
    }

    private String resolveDayName(LocalDate date, String fallback) {
        if (fallback != null && !fallback.isBlank()) {
            return fallback.trim();
        }
        return date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }
}
