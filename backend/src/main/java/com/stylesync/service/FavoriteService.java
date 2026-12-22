package com.stylesync.service;

import com.stylesync.dto.favorite.FavoriteDto;
import com.stylesync.entity.Favorite;
import com.stylesync.entity.Outfit;
import com.stylesync.entity.User;
import com.stylesync.exception.ConflictException;
import com.stylesync.exception.ResourceNotFoundException;
import com.stylesync.repository.FavoriteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserService userService;
    private final OutfitService outfitService;

    public FavoriteService(FavoriteRepository favoriteRepository, UserService userService, OutfitService outfitService) {
        this.favoriteRepository = favoriteRepository;
        this.userService = userService;
        this.outfitService = outfitService;
    }

    public List<FavoriteDto> listFavorites(Long userId) {
        return favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(FavoriteDto::fromEntity)
                .toList();
    }

    @Transactional
    public FavoriteDto addFavorite(Long userId, Long outfitId) {
        if (favoriteRepository.existsByUserIdAndOutfitId(userId, outfitId)) {
            throw new ConflictException("This outfit is already in your favorites.");
        }
        User user = userService.getEntity(userId);
        Outfit outfit = outfitService.getEntity(outfitId);
        return FavoriteDto.fromEntity(favoriteRepository.save(new Favorite(user, outfit)));
    }

    @Transactional
    public Map<String, Object> toggleFavorite(Long userId, Long outfitId) {
        Optional<Favorite> existing = favoriteRepository.findByUserIdAndOutfitId(userId, outfitId);
        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            return Map.of("outfitId", outfitId, "favorited", false);
        }
        User user = userService.getEntity(userId);
        Outfit outfit = outfitService.getEntity(outfitId);
        favoriteRepository.save(new Favorite(user, outfit));
        return Map.of("outfitId", outfitId, "favorited", true);
    }

    @Transactional
    public void removeFavorite(Long userId, Long outfitId) {
        if (!favoriteRepository.existsByUserIdAndOutfitId(userId, outfitId)) {
            throw new ResourceNotFoundException("Favorite", "outfitId", outfitId);
        }
        favoriteRepository.deleteByUserIdAndOutfitId(userId, outfitId);
    }
}
