package com.stylesync.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "outfit_recommendations")
public class OutfitRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_recommendation_user"))
    private User user;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "outfit_id", nullable = false, foreignKey = @ForeignKey(name = "fk_recommendation_outfit"))
    private Outfit outfit;

    @Column(name = "requested_occasion", length = 60)
    private String requestedOccasion;

    @Column(name = "requested_style", length = 60)
    private String requestedStyle;

    @Column(name = "requested_color", length = 50)
    private String requestedColor;

    @Column(name = "requested_season", length = 40)
    private String requestedSeason;

    @Column(name = "match_score", nullable = false)
    private int matchScore;

    @Column(name = "reasoning", length = 600)
    private String reasoning;

    @Column(name = "engine_source", length = 30, nullable = false)
    private String engineSource = "RULE_BASED";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public OutfitRecommendation() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Outfit getOutfit() { return outfit; }
    public void setOutfit(Outfit outfit) { this.outfit = outfit; }

    public String getRequestedOccasion() { return requestedOccasion; }
    public void setRequestedOccasion(String requestedOccasion) { this.requestedOccasion = requestedOccasion; }

    public String getRequestedStyle() { return requestedStyle; }
    public void setRequestedStyle(String requestedStyle) { this.requestedStyle = requestedStyle; }

    public String getRequestedColor() { return requestedColor; }
    public void setRequestedColor(String requestedColor) { this.requestedColor = requestedColor; }

    public String getRequestedSeason() { return requestedSeason; }
    public void setRequestedSeason(String requestedSeason) { this.requestedSeason = requestedSeason; }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }

    public String getReasoning() { return reasoning; }
    public void setReasoning(String reasoning) { this.reasoning = reasoning; }

    public String getEngineSource() { return engineSource; }
    public void setEngineSource(String engineSource) { this.engineSource = engineSource; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
