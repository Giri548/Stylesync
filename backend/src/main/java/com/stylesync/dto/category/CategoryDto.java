package com.stylesync.dto.category;

import com.stylesync.entity.Category;

import java.time.LocalDateTime;

public class CategoryDto {
    private Long id;
    private String name;
    private String description;
    private String icon;
    private String colorHex;
    private String status;
    private long itemCount;
    private LocalDateTime createdAt;

    public static CategoryDto fromEntity(Category cat, long itemCount) {
        CategoryDto dto = new CategoryDto();
        dto.id = cat.getId();
        dto.name = cat.getName();
        dto.description = cat.getDescription();
        dto.icon = cat.getIcon();
        dto.colorHex = cat.getColorHex();
        dto.status = cat.getStatus();
        dto.itemCount = itemCount;
        dto.createdAt = cat.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getIcon() { return icon; }
    public String getColorHex() { return colorHex; }
    public String getStatus() { return status; }
    public long getItemCount() { return itemCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
