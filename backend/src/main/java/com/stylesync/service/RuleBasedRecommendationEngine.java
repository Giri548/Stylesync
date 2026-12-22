package com.stylesync.service;

import com.stylesync.dto.recommendation.RecommendationRequest;
import com.stylesync.entity.Outfit;
import com.stylesync.entity.User;
import com.stylesync.entity.WardrobeItem;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RuleBasedRecommendationEngine implements RecommendationStrategy {

    @Override
    public String engineName() {
        return "RULE_BASED";
    }

    @Override
    public List<ScoredOutfit> recommend(
            User user,
            List<WardrobeItem> userWardrobe,
            List<Outfit> availableOutfits,
            RecommendationRequest request
    ) {
        Set<String> wardrobeColors = userWardrobe.stream()
                .map(w -> w.getColor().toLowerCase())
                .collect(Collectors.toSet());

        String reqOcc = normalize(request.getOccasion());
        String reqStyle = normalize(request.getStyle());
        String reqColor = normalize(request.getColor());
        String reqSeason = normalize(request.getSeason());
        String reqKeyword = normalize(request.getKeyword());
        String userPrefStyle = normalize(user.getStylePreference());

        List<ScoredOutfit> scored = new ArrayList<>();

        for (Outfit outfit : availableOutfits) {
            int score = 68;
            List<String> reasons = new ArrayList<>();

            // Occasion match (+12)
            if (reqOcc != null) {
                if (outfit.getOccasion().equalsIgnoreCase(reqOcc)) {
                    score += 12;
                    reasons.add("Tailored specifically for " + outfit.getOccasion());
                } else {
                    score -= 6;
                }
            } else {
                score += 5;
            }

            // Style match (+10)
            if (reqStyle != null) {
                if (outfit.getStyle().equalsIgnoreCase(reqStyle)) {
                    score += 10;
                    reasons.add("Matches " + outfit.getStyle() + " aesthetic");
                } else {
                    score -= 4;
                }
            } else if (userPrefStyle != null && outfit.getStyle().equalsIgnoreCase(userPrefStyle)) {
                score += 7;
                reasons.add("Aligned with your profile aesthetic (" + outfit.getStyle() + ")");
            }

            // Color match (+6)
            String domColor = outfit.getDominantColor() != null ? outfit.getDominantColor() : "";
            if (reqColor != null) {
                if (domColor.equalsIgnoreCase(reqColor)) {
                    score += 6;
                    reasons.add("Highlights your requested " + reqColor + " palette");
                }
            } else if (!wardrobeColors.isEmpty() && wardrobeColors.contains(domColor.toLowerCase())) {
                score += 5;
                reasons.add("Harmonizes with " + domColor + " pieces in your wardrobe");
            }

            // Season compatibility (+5)
            if (reqSeason != null) {
                if (outfit.getSeason().equalsIgnoreCase(reqSeason) || outfit.getSeason().equalsIgnoreCase("All Season")) {
                    score += 5;
                    reasons.add("Climate-ready for " + outfit.getSeason());
                } else {
                    score -= 5;
                }
            } else {
                score += 3;
            }

            // Keyword relevance (+4)
            if (reqKeyword != null) {
                String haystack = (outfit.getTitle() + " " + outfit.getStyle() + " " +
                        outfit.getOccasion() + " " + (outfit.getItemsList() != null ? outfit.getItemsList() : "") + " " +
                        (outfit.getNotes() != null ? outfit.getNotes() : "")).toLowerCase();
                if (haystack.contains(reqKeyword.toLowerCase())) {
                    score += 4;
                    reasons.add("Matches keyword '" + reqKeyword + "'");
                } else {
                    continue;
                }
            }

            // Featured bonus
            if (outfit.isFeatured()) {
                score += 2;
            }

            int clamped = Math.max(55, Math.min(99, score));
            String reasonText = reasons.isEmpty()
                    ? "Balanced neutral silhouette curated for versatile everyday wear."
                    : String.join(" · ", reasons) + ".";

            scored.add(new ScoredOutfit(outfit, clamped, reasonText));
        }

        int limit = request.getLimit() > 0 ? Math.min(request.getLimit(), 20) : 6;
        return scored.stream()
                .sorted(Comparator.comparingInt(ScoredOutfit::matchScore).reversed())
                .limit(limit)
                .toList();
    }

    private String normalize(String s) {
        if (s == null || s.isBlank() || s.equalsIgnoreCase("All")) {
            return null;
        }
        return s.trim();
    }
}
