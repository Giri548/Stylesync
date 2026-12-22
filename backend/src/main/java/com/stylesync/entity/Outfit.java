package com.stylesync.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "outfits")
public class Outfit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", length = 150, nullable = false)
    private String title;

    @Column(name = "occasion", length = 50, nullable = false)
    private String occasion;

    @Column(name = "style", length = 60, nullable = false)
    private String style;

    @Column(name = "season", length = 40, nullable = false)
    private String season = "All Season";

    @Column(name = "dominant_color", length = 50)
    private String dominantColor = "Beige";

    @Column(name = "palette", length = 255)
    private String palette = "#E8DFD3,#FFFFFF,#141210";

    @Column(name = "weather_note", length = 100)
    private String weatherNote = "18°C · Mild & Clear";

    @Column(name = "match_score", nullable = false)
    private int matchScore = 92;

    @Column(name = "featured", nullable = false)
    private boolean featured = false;

    @Column(name = "status", length = 20, nullable = false)
    private String status = "Published";

    @Column(name = "items_list", length = 1000)
    private String itemsList;

    @Column(name = "notes", length = 800)
    private String notes;

    @Column(name = "image_path", length = 500)
    private String imagePath;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", foreignKey = @ForeignKey(name = "fk_outfit_creator"))
    private User createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Outfit() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public String getPalette() { return palette; }
    public void setPalette(String palette) { this.palette = palette; }

    public String getWeatherNote() { return weatherNote; }
    public void setWeatherNote(String weatherNote) { this.weatherNote = weatherNote; }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getItemsList() { return itemsList; }
    public void setItemsList(String itemsList) { this.itemsList = itemsList; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
