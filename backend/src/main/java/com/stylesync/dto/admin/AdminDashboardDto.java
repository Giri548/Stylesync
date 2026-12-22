package com.stylesync.dto.admin;

import com.stylesync.dto.recommendation.RecommendationDto;
import com.stylesync.dto.user.UserDto;

import java.util.List;
import java.util.Map;

public class AdminDashboardDto {

    private long totalUsers;
    private long activeUsers;
    private long totalOutfits;
    private long featuredOutfits;
    private long totalCategories;
    private long totalWardrobeItems;
    private long totalRecommendations;
    private long totalPlans;
    private long totalFavorites;
    private Map<String, Long> outfitsByOccasion;
    private Map<String, Long> outfitsByStyle;
    private Map<String, Long> wardrobeByCategory;
    private List<UserDto> recentUsers;
    private List<RecommendationDto> recentRecommendations;

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }

    public long getActiveUsers() { return activeUsers; }
    public void setActiveUsers(long activeUsers) { this.activeUsers = activeUsers; }

    public long getTotalOutfits() { return totalOutfits; }
    public void setTotalOutfits(long totalOutfits) { this.totalOutfits = totalOutfits; }

    public long getFeaturedOutfits() { return featuredOutfits; }
    public void setFeaturedOutfits(long featuredOutfits) { this.featuredOutfits = featuredOutfits; }

    public long getTotalCategories() { return totalCategories; }
    public void setTotalCategories(long totalCategories) { this.totalCategories = totalCategories; }

    public long getTotalWardrobeItems() { return totalWardrobeItems; }
    public void setTotalWardrobeItems(long totalWardrobeItems) { this.totalWardrobeItems = totalWardrobeItems; }

    public long getTotalRecommendations() { return totalRecommendations; }
    public void setTotalRecommendations(long totalRecommendations) { this.totalRecommendations = totalRecommendations; }

    public long getTotalPlans() { return totalPlans; }
    public void setTotalPlans(long totalPlans) { this.totalPlans = totalPlans; }

    public long getTotalFavorites() { return totalFavorites; }
    public void setTotalFavorites(long totalFavorites) { this.totalFavorites = totalFavorites; }

    public Map<String, Long> getOutfitsByOccasion() { return outfitsByOccasion; }
    public void setOutfitsByOccasion(Map<String, Long> outfitsByOccasion) { this.outfitsByOccasion = outfitsByOccasion; }

    public Map<String, Long> getOutfitsByStyle() { return outfitsByStyle; }
    public void setOutfitsByStyle(Map<String, Long> outfitsByStyle) { this.outfitsByStyle = outfitsByStyle; }

    public Map<String, Long> getWardrobeByCategory() { return wardrobeByCategory; }
    public void setWardrobeByCategory(Map<String, Long> wardrobeByCategory) { this.wardrobeByCategory = wardrobeByCategory; }

    public List<UserDto> getRecentUsers() { return recentUsers; }
    public void setRecentUsers(List<UserDto> recentUsers) { this.recentUsers = recentUsers; }

    public List<RecommendationDto> getRecentRecommendations() { return recentRecommendations; }
    public void setRecentRecommendations(List<RecommendationDto> recentRecommendations) { this.recentRecommendations = recentRecommendations; }
}
