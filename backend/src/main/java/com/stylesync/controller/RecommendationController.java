package com.stylesync.controller;

import com.stylesync.dto.common.ApiResponse;
import com.stylesync.dto.outfit.OutfitDto;
import com.stylesync.dto.recommendation.RecommendationDto;
import com.stylesync.dto.recommendation.RecommendationRequest;
import com.stylesync.security.CustomUserDetails;
import com.stylesync.service.OutfitService;
import com.stylesync.service.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final OutfitService outfitService;

    public RecommendationController(RecommendationService recommendationService, OutfitService outfitService) {
        this.recommendationService = recommendationService;
        this.outfitService = outfitService;
    }

    @GetMapping("/outfits")
    public ResponseEntity<ApiResponse<List<OutfitDto>>> browseOutfits(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(required = false) String occasion,
            @RequestParam(required = false) String style,
            @RequestParam(required = false) String season,
            @RequestParam(required = false) String search
    ) {
        Long uid = principal != null ? principal.getId() : null;
        return ResponseEntity.ok(ApiResponse.ok(outfitService.listPublished(uid, occasion, style, season, search)));
    }

    @GetMapping("/outfits/{id}")
    public ResponseEntity<ApiResponse<OutfitDto>> getOutfit(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long id
    ) {
        Long uid = principal != null ? principal.getId() : null;
        return ResponseEntity.ok(ApiResponse.ok(outfitService.getById(id, uid)));
    }

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<List<RecommendationDto>>> generate(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestBody RecommendationRequest request
    ) {
        List<RecommendationDto> results = recommendationService.generateAndSave(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Outfit recommendations generated.", results));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<RecommendationDto>>> history(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(recommendationService.getUserHistory(principal.getId())));
    }

    @DeleteMapping("/history/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteHistory(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long id
    ) {
        recommendationService.deleteHistoryRecord(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Recommendation history entry removed.", null));
    }
}
