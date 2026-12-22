package com.stylesync.dto.user;

import jakarta.validation.constraints.Size;

import java.util.List;

public class UpdateProfileRequest {

    @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
    private String fullName;

    @Size(max = 120)
    private String location;

    @Size(max = 500)
    private String bio;

    @Size(max = 60)
    private String stylePreference;

    @Size(max = 40)
    private String bodyShape;

    private List<String> preferredPalette;
    private String sizeTop;
    private String sizeBottom;
    private String sizeShoe;
    private Boolean notifyDailyLook;
    private Boolean notifyWeatherAlerts;
    private Boolean notifyWeeklyDigest;
    private Boolean notifyNewCollections;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getStylePreference() { return stylePreference; }
    public void setStylePreference(String stylePreference) { this.stylePreference = stylePreference; }

    public String getBodyShape() { return bodyShape; }
    public void setBodyShape(String bodyShape) { this.bodyShape = bodyShape; }

    public List<String> getPreferredPalette() { return preferredPalette; }
    public void setPreferredPalette(List<String> preferredPalette) { this.preferredPalette = preferredPalette; }

    public String getSizeTop() { return sizeTop; }
    public void setSizeTop(String sizeTop) { this.sizeTop = sizeTop; }

    public String getSizeBottom() { return sizeBottom; }
    public void setSizeBottom(String sizeBottom) { this.sizeBottom = sizeBottom; }

    public String getSizeShoe() { return sizeShoe; }
    public void setSizeShoe(String sizeShoe) { this.sizeShoe = sizeShoe; }

    public Boolean getNotifyDailyLook() { return notifyDailyLook; }
    public void setNotifyDailyLook(Boolean notifyDailyLook) { this.notifyDailyLook = notifyDailyLook; }

    public Boolean getNotifyWeatherAlerts() { return notifyWeatherAlerts; }
    public void setNotifyWeatherAlerts(Boolean notifyWeatherAlerts) { this.notifyWeatherAlerts = notifyWeatherAlerts; }

    public Boolean getNotifyWeeklyDigest() { return notifyWeeklyDigest; }
    public void setNotifyWeeklyDigest(Boolean notifyWeeklyDigest) { this.notifyWeeklyDigest = notifyWeeklyDigest; }

    public Boolean getNotifyNewCollections() { return notifyNewCollections; }
    public void setNotifyNewCollections(Boolean notifyNewCollections) { this.notifyNewCollections = notifyNewCollections; }
}
