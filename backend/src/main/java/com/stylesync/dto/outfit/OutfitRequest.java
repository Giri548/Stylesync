package com.stylesync.dto.outfit;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class OutfitRequest {

    @NotBlank(message = "Outfit title is required")
    private String title;

    @NotBlank(message = "Occasion is required")
    private String occasion;

    @NotBlank(message = "Style is required")
    private String style;

    private String season = "All Season";
    private String dominantColor = "Beige";
    private List<String> palette = List.of("#E8DFD3", "#FFFFFF", "#141210");
    private String weatherNote = "18°C · Mild & Clear";

    @Min(50) @Max(100)
    private int matchScore = 92;

    private boolean featured = false;
    private String status = "Published";
    private List<String> items = List.of();
    private String notes;
    private String imagePath;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getOccasion() { return occasion; }
    public void setOccasion(String occasion) { this.occasion = occasion; }

    public String getStyle() { return style; }
    public void setStyle(String style) { this.style = style; }

    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }

    public String getDominantColor() { return dominantColor; }
    public void setDominantColor(String dominantColor) { this.dominantColor = dominantColor; }

    public List<String> getPalette() { return palette; }
    public void setPalette(List<String> palette) { this.palette = palette; }

    public String getWeatherNote() { return weatherNote; }
    public void setWeatherNote(String weatherNote) { this.weatherNote = weatherNote; }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<String> getItems() { return items; }
    public void setItems(List<String> items) { this.items = items; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
