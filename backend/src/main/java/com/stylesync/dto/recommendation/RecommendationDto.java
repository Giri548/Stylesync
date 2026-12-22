package com.stylesync.dto.recommendation;

import com.stylesync.dto.outfit.OutfitDto;
import com.stylesync.entity.OutfitRecommendation;

import java.time.LocalDateTime;

public class RecommendationDto {

    private Long id;
    private Long userId;
    private String userName;
    private OutfitDto outfit;
    private String requestedOccasion;
    private String requestedStyle;
    private String requestedColor;
    private String requestedSeason;
    private int matchScore;
    private String reasoning;
    private String engineSource;
    private LocalDateTime createdAt;

    public static RecommendationDto fromEntity(OutfitRecommendation rec, boolean favorited) {
        RecommendationDto dto = new RecommendationDto();
        dto.id = rec.getId();
        dto.userId = rec.getUser().getId();
        dto.userName = rec.getUser().getFullName();
        dto.outfit = OutfitDto.fromEntity(rec.getOutfit(), favorited);
        dto.requestedOccasion = rec.getRequestedOccasion();
        dto.requestedStyle = rec.getRequestedStyle();
        dto.requestedColor = rec.getRequestedColor();
        dto.requestedSeason = rec.getRequestedSeason();
        dto.matchScore = rec.getMatchScore();
        dto.reasoning = rec.getReasoning();
        dto.engineSource = rec.getEngineSource();
        dto.createdAt = rec.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getUserName() { return userName; }
    public OutfitDto getOutfit() { return outfit; }
    public String getRequestedOccasion() { return requestedOccasion; }
    public String getRequestedStyle() { return requestedStyle; }
    public String getRequestedColor() { return requestedColor; }
    public String getRequestedSeason() { return requestedSeason; }
    public int getMatchScore() { return matchScore; }
    public String getReasoning() { return reasoning; }
    public String getEngineSource() { return engineSource; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
