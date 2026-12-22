package com.stylesync.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", length = 120, nullable = false)
    private String fullName;

    @Column(name = "email", length = 150, nullable = false, unique = true)
    private String email;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "location", length = 120)
    private String location;

    @Column(name = "bio", length = 500)
    private String bio;

    @Column(name = "style_preference", length = 60)
    private String stylePreference = "Quiet Luxury";

    @Column(name = "body_shape", length = 40)
    private String bodyShape;

    @Column(name = "preferred_palette", length = 255)
    private String preferredPalette = "Cream,Beige,Black,White";

    @Column(name = "size_top", length = 20)
    private String sizeTop;

    @Column(name = "size_bottom", length = 20)
    private String sizeBottom;

    @Column(name = "size_shoe", length = 20)
    private String sizeShoe;

    @Column(name = "avatar_path", length = 500)
    private String avatarPath;

    @Column(name = "notify_daily_look", nullable = false)
    private boolean notifyDailyLook = true;

    @Column(name = "notify_weather_alerts", nullable = false)
    private boolean notifyWeatherAlerts = true;

    @Column(name = "notify_weekly_digest", nullable = false)
    private boolean notifyWeeklyDigest = false;

    @Column(name = "notify_new_collections", nullable = false)
    private boolean notifyNewCollections = true;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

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

    public User() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getStylePreference() { return stylePreference; }
    public void setStylePreference(String stylePreference) { this.stylePreference = stylePreference; }

    public String getBodyShape() { return bodyShape; }
    public void setBodyShape(String bodyShape) { this.bodyShape = bodyShape; }

    public String getPreferredPalette() { return preferredPalette; }
    public void setPreferredPalette(String preferredPalette) { this.preferredPalette = preferredPalette; }

    public String getSizeTop() { return sizeTop; }
    public void setSizeTop(String sizeTop) { this.sizeTop = sizeTop; }

    public String getSizeBottom() { return sizeBottom; }
    public void setSizeBottom(String sizeBottom) { this.sizeBottom = sizeBottom; }

    public String getSizeShoe() { return sizeShoe; }
    public void setSizeShoe(String sizeShoe) { this.sizeShoe = sizeShoe; }

    public String getAvatarPath() { return avatarPath; }
    public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; }

    public boolean isNotifyDailyLook() { return notifyDailyLook; }
    public void setNotifyDailyLook(boolean notifyDailyLook) { this.notifyDailyLook = notifyDailyLook; }

    public boolean isNotifyWeatherAlerts() { return notifyWeatherAlerts; }
    public void setNotifyWeatherAlerts(boolean notifyWeatherAlerts) { this.notifyWeatherAlerts = notifyWeatherAlerts; }

    public boolean isNotifyWeeklyDigest() { return notifyWeeklyDigest; }
    public void setNotifyWeeklyDigest(boolean notifyWeeklyDigest) { this.notifyWeeklyDigest = notifyWeeklyDigest; }

    public boolean isNotifyNewCollections() { return notifyNewCollections; }
    public void setNotifyNewCollections(boolean notifyNewCollections) { this.notifyNewCollections = notifyNewCollections; }

    public Set<Role> getRoles() { return roles; }
    public void setRoles(Set<Role> roles) { this.roles = roles; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
