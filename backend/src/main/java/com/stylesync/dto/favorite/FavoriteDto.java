package com.stylesync.dto.favorite;

import com.stylesync.dto.outfit.OutfitDto;
import com.stylesync.entity.Favorite;

import java.time.LocalDateTime;

public class FavoriteDto {

    private Long id;
    private OutfitDto outfit;
    private LocalDateTime savedAt;

    public static FavoriteDto fromEntity(Favorite fav) {
        FavoriteDto dto = new FavoriteDto();
        dto.id = fav.getId();
        dto.outfit = OutfitDto.fromEntity(fav.getOutfit(), true);
        dto.savedAt = fav.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public OutfitDto getOutfit() { return outfit; }
    public LocalDateTime getSavedAt() { return savedAt; }
}
