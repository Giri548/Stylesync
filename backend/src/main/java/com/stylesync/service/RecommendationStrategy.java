package com.stylesync.service;

import com.stylesync.dto.recommendation.RecommendationRequest;
import com.stylesync.entity.Outfit;
import com.stylesync.entity.User;
import com.stylesync.entity.WardrobeItem;

import java.util.List;

/**
 * Pluggable strategy interface for outfit recommendations.
 * Currently implemented by {@link RuleBasedRecommendationEngine}.
 * Future AI integrations (e.g., Gemini / OpenAI API) can add another
 * implementation and switch via app.recommendation.engine=AI_API.
 */
public interface RecommendationStrategy {

    record ScoredOutfit(Outfit outfit, int matchScore, String reasoning) {}

    String engineName();

    List<ScoredOutfit> recommend(
            User user,
            List<WardrobeItem> userWardrobe,
            List<Outfit> availableOutfits,
            RecommendationRequest request
    );
}
