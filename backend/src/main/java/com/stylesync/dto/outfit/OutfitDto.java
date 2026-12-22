package com.stylesync.dto.outfit;

import com.stylesync.entity.Outfit;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class OutfitDto {

    private Long id;
    private String title;
    private String occasion;
    private String style;
    private String season;
    private String dominantColor;
    private List<String> palette;
    private String weatherNote;
    private int matchScore;
    private boolean featured;
    private String status;
    private List<String> items;
    private String notes;
    private String imagePath;
    private boolean favorited;
    private LocalDateTime createdAt;

    public static OutfitDto fromEntity(Outfit outfit, boolean favorited) {
        OutfitDto dto = new OutfitDto();
        dto.id = outfit.getId();
        dto.title = outfit.getTitle();
        dto.occasion = outfit.getOccasion();
        dto.style = outfit.getStyle();
        dto.season = outfit.getSeason();
        dto.dominantColor = outfit.getDominantColor();
        dto.palette = splitCsv(outfit.getPalette());
        dto.weatherNote = outfit.getWeatherNote();
        dto.matchScore = outfit.getMatchScore();
        dto.featured = outfit.isFeatured();
        dto.status = outfit.getStatus();
        dto.items = splitCsv(outfit.getItemsList());
        dto.notes = outfit.getNotes();
        dto.imagePath = outfit.getImagePath();
        dto.favorited = favorited;
        dto.createdAt = outfit.getCreatedAt();
        return dto;
    }

    private static List<String> splitCsv(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getOccasion() { return occasion; }
    public String getStyle() { return style; }
    public String getSeason() { return season; }
    public String getDominantColor() { return dominantColor; }
    public List<String> getPalette() { return palette; }
    public String getWeatherNote() { return weatherNote; }
    public int getMatchScore() { return matchScore; }
    public boolean isFeatured() { return featured; }
    public String getStatus() { return status; }
    public List<String> getItems() { return items; }
    public String getNotes() { return notes; }
    public String getImagePath() { return imagePath; }
    public boolean isFavorited() { return favorited; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
