package com.stylesync.dto.user;

import com.stylesync.entity.User;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class UserDto {

    private Long id;
    private String fullName;
    private String email;
    private boolean active;
    private String role;
    private List<String> roles;
    private String location;
    private String bio;
    private String stylePreference;
    private String bodyShape;
    private List<String> preferredPalette;
    private String sizeTop;
    private String sizeBottom;
    private String sizeShoe;
    private String avatarPath;
    private boolean notifyDailyLook;
    private boolean notifyWeatherAlerts;
    private boolean notifyWeeklyDigest;
    private boolean notifyNewCollections;
    private LocalDateTime createdAt;

    public static UserDto fromEntity(User user) {
        UserDto dto = new UserDto();
        dto.id = user.getId();
        dto.fullName = user.getFullName();
        dto.email = user.getEmail();
        dto.active = user.isActive();
        dto.roles = user.getRoles().stream().map(r -> r.getName().name()).sorted().toList();
        dto.role = dto.roles.contains("ROLE_ADMIN") ? "Admin" : "User";
        dto.location = user.getLocation();
        dto.bio = user.getBio();
        dto.stylePreference = user.getStylePreference();
        dto.bodyShape = user.getBodyShape();
        dto.preferredPalette = (user.getPreferredPalette() == null || user.getPreferredPalette().isBlank())
                ? List.of()
                : Arrays.stream(user.getPreferredPalette().split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
        dto.sizeTop = user.getSizeTop();
        dto.sizeBottom = user.getSizeBottom();
        dto.sizeShoe = user.getSizeShoe();
        dto.avatarPath = user.getAvatarPath();
        dto.notifyDailyLook = user.isNotifyDailyLook();
        dto.notifyWeatherAlerts = user.isNotifyWeatherAlerts();
        dto.notifyWeeklyDigest = user.isNotifyWeeklyDigest();
        dto.notifyNewCollections = user.isNotifyNewCollections();
        dto.createdAt = user.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public boolean isActive() { return active; }
    public String getRole() { return role; }
    public List<String> getRoles() { return roles; }
    public String getLocation() { return location; }
    public String getBio() { return bio; }
    public String getStylePreference() { return stylePreference; }
    public String getBodyShape() { return bodyShape; }
    public List<String> getPreferredPalette() { return preferredPalette; }
    public String getSizeTop() { return sizeTop; }
    public String getSizeBottom() { return sizeBottom; }
    public String getSizeShoe() { return sizeShoe; }
    public String getAvatarPath() { return avatarPath; }
    public boolean isNotifyDailyLook() { return notifyDailyLook; }
    public boolean isNotifyWeatherAlerts() { return notifyWeatherAlerts; }
    public boolean isNotifyWeeklyDigest() { return notifyWeeklyDigest; }
    public boolean isNotifyNewCollections() { return notifyNewCollections; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
