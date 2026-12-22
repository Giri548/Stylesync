package com.stylesync.dto.planner;

import com.stylesync.dto.outfit.OutfitDto;
import com.stylesync.entity.OutfitPlan;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class OutfitPlanDto {

    private Long id;
    private Long userId;
    private LocalDate planDate;
    private String dayOfWeek;
    private String occasion;
    private String notes;
    private OutfitDto outfit;
    private LocalDateTime createdAt;

    public static OutfitPlanDto fromEntity(OutfitPlan plan, boolean favorited) {
        OutfitPlanDto dto = new OutfitPlanDto();
        dto.id = plan.getId();
        dto.userId = plan.getUser().getId();
        dto.planDate = plan.getPlanDate();
        dto.dayOfWeek = plan.getDayOfWeek();
        dto.occasion = plan.getOccasion();
        dto.notes = plan.getNotes();
        dto.outfit = OutfitDto.fromEntity(plan.getOutfit(), favorited);
        dto.createdAt = plan.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public LocalDate getPlanDate() { return planDate; }
    public String getDayOfWeek() { return dayOfWeek; }
    public String getOccasion() { return occasion; }
    public String getNotes() { return notes; }
    public OutfitDto getOutfit() { return outfit; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
