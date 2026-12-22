package com.stylesync.controller;

import com.stylesync.dto.common.ApiResponse;
import com.stylesync.dto.favorite.FavoriteDto;
import com.stylesync.security.CustomUserDetails;
import com.stylesync.service.FavoriteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FavoriteDto>>> listFavorites(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(favoriteService.listFavorites(principal.getId())));
    }

    @PostMapping("/{outfitId}")
    public ResponseEntity<ApiResponse<FavoriteDto>> addFavorite(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long outfitId
    ) {
        FavoriteDto saved = favoriteService.addFavorite(principal.getId(), outfitId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Outfit added to favorites.", saved));
    }

    @PostMapping("/{outfitId}/toggle")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleFavorite(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long outfitId
    ) {
        Map<String, Object> result = favoriteService.toggleFavorite(principal.getId(), outfitId);
        boolean added = Boolean.TRUE.equals(result.get("favorited"));
        return ResponseEntity.ok(ApiResponse.ok(
                added ? "Added to favorites." : "Removed from favorites.", result));
    }

    @DeleteMapping("/{outfitId}")
    public ResponseEntity<ApiResponse<Void>> removeFavorite(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long outfitId
    ) {
        favoriteService.removeFavorite(principal.getId(), outfitId);
        return ResponseEntity.ok(ApiResponse.ok("Outfit removed from favorites.", null));
    }
}
