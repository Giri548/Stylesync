package com.stylesync.service;

import com.stylesync.dto.recommendation.RecommendationDto;
import com.stylesync.dto.recommendation.RecommendationRequest;
import com.stylesync.entity.Outfit;
import com.stylesync.entity.OutfitRecommendation;
import com.stylesync.entity.User;
import com.stylesync.entity.WardrobeItem;
import com.stylesync.exception.ResourceNotFoundException;
import com.stylesync.repository.FavoriteRepository;
import com.stylesync.repository.OutfitRecommendationRepository;
import com.stylesync.repository.OutfitRepository;
import com.stylesync.repository.WardrobeItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class RecommendationService {

    private final RecommendationStrategy recommendationStrategy;
    private final OutfitRepository outfitRepository;
    private final WardrobeItemRepository wardrobeRepository;
    private final OutfitRecommendationRepository recommendationRepository;
    private final FavoriteRepository favoriteRepository;
    private final UserService userService;

    public RecommendationService(
            RecommendationStrategy recommendationStrategy,
            OutfitRepository outfitRepository,
            WardrobeItemRepository wardrobeRepository,
            OutfitRecommendationRepository recommendationRepository,
            FavoriteRepository favoriteRepository,
            UserService userService
    ) {
        this.recommendationStrategy = recommendationStrategy;
        this.outfitRepository = outfitRepository;
        this.wardrobeRepository = wardrobeRepository;
        this.recommendationRepository = recommendationRepository;
        this.favoriteRepository = favoriteRepository;
        this.userService = userService;
    }

    @Transactional
    public List<RecommendationDto> generateAndSave(Long userId, RecommendationRequest request) {
        User user = userService.getEntity(userId);
        List<WardrobeItem> wardrobe = wardrobeRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<Outfit> published = outfitRepository.findByStatusOrderByMatchScoreDescCreatedAtDesc("Published");

        List<RecommendationStrategy.ScoredOutfit> results =
                recommendationStrategy.recommend(user, wardrobe, published, request);

        List<RecommendationDto> response = new ArrayList<>();
        for (RecommendationStrategy.ScoredOutfit scored : results) {
            OutfitRecommendation record = new OutfitRecommendation();
            record.setUser(user);
            record.setOutfit(scored.outfit());
            record.setRequestedOccasion(request.getOccasion());
            record.setRequestedStyle(request.getStyle());
            record.setRequestedColor(request.getColor());
            record.setRequestedSeason(request.getSeason());
            record.setMatchScore(scored.matchScore());
            record.setReasoning(scored.reasoning());
            record.setEngineSource(recommendationStrategy.engineName());

            OutfitRecommendation saved = recommendationRepository.save(record);
            boolean fav = favoriteRepository.existsByUserIdAndOutfitId(userId, scored.outfit().getId());
            response.add(RecommendationDto.fromEntity(saved, fav));
        }

        return response;
    }

    public List<RecommendationDto> getUserHistory(Long userId) {
        return recommendationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(r -> RecommendationDto.fromEntity(
                        r,
                        favoriteRepository.existsByUserIdAndOutfitId(userId, r.getOutfit().getId())
                ))
                .toList();
    }

    @Transactional
    public void deleteHistoryRecord(Long userId, Long historyId) {
        OutfitRecommendation rec = recommendationRepository.findByIdAndUserId(historyId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recommendation history", "id", historyId));
        recommendationRepository.delete(rec);
    }
}
