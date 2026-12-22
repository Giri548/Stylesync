package com.stylesync.dto.wardrobe;

import com.stylesync.entity.WardrobeItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WardrobeItemDto {

    private Long id;
    private Long userId;
    private Long categoryId;
    private String categoryName;
    private String name;
    private String brand;
    private String color;
    private String colorHex;
    private String season;
    private String occasion;
    private String size;
    private BigDecimal price;
    private int wearCount;
    private String notes;
    private String imagePath;
    private LocalDateTime createdAt;

    public static WardrobeItemDto fromEntity(WardrobeItem item) {
        WardrobeItemDto dto = new WardrobeItemDto();
        dto.id = item.getId();
        dto.userId = item.getUser().getId();
        dto.categoryId = item.getCategory().getId();
        dto.categoryName = item.getCategory().getName();
        dto.name = item.getName();
        dto.brand = item.getBrand();
        dto.color = item.getColor();
        dto.colorHex = item.getColorHex();
        dto.season = item.getSeason();
        dto.occasion = item.getOccasion();
        dto.size = item.getSize();
        dto.price = item.getPrice();
        dto.wearCount = item.getWearCount();
        dto.notes = item.getNotes();
        dto.imagePath = item.getImagePath();
        dto.createdAt = item.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public String getName() { return name; }
    public String getBrand() { return brand; }
    public String getColor() { return color; }
    public String getColorHex() { return colorHex; }
    public String getSeason() { return season; }
    public String getOccasion() { return occasion; }
    public String getSize() { return size; }
    public BigDecimal getPrice() { return price; }
    public int getWearCount() { return wearCount; }
    public String getNotes() { return notes; }
    public String getImagePath() { return imagePath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
