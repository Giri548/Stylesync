package com.stylesync.dto.planner;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class OutfitPlanRequest {

    @NotNull(message = "Outfit ID is required")
    private Long outfitId;

    @NotNull(message = "Plan date is required")
    private LocalDate planDate;

    private String dayOfWeek;
    private String occasion;
    private String notes;

    public Long getOutfitId() { return outfitId; }
    public void setOutfitId(Long outfitId) { this.outfitId = outfitId; }

    public LocalDate getPlanDate() { return planDate; }
    public void setPlanDate(LocalDate planDate) { this.planDate = planDate; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public String getOccasion() { return occasion; }
    public void setOccasion(String occasion) { this.occasion = occasion; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
