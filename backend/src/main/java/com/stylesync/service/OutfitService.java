package com.stylesync.service;

import com.stylesync.dto.outfit.OutfitDto;
import com.stylesync.dto.outfit.OutfitRequest;
import com.stylesync.entity.Outfit;
import com.stylesync.entity.User;
import com.stylesync.exception.ResourceNotFoundException;
import com.stylesync.repository.FavoriteRepository;
import com.stylesync.repository.OutfitPlanRepository;
import com.stylesync.repository.OutfitRecommendationRepository;
import com.stylesync.repository.OutfitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class OutfitService {

    private final OutfitRepository outfitRepository;
    private final FavoriteRepository favoriteRepository;
    private final OutfitPlanRepository outfitPlanRepository;
    private final OutfitRecommendationRepository recommendationRepository;
    private final UserService userService;
    private final FileStorageService fileStorageService;

    public OutfitService(
            OutfitRepository outfitRepository,
            FavoriteRepository favoriteRepository,
            OutfitPlanRepository outfitPlanRepository,
            OutfitRecommendationRepository recommendationRepository,
            UserService userService,
            FileStorageService fileStorageService
    ) {
        this.outfitRepository = outfitRepository;
        this.favoriteRepository = favoriteRepository;
        this.outfitPlanRepository = outfitPlanRepository;
        this.recommendationRepository = recommendationRepository;
        this.userService = userService;
        this.fileStorageService = fileStorageService;
    }

    public List<OutfitDto> listPublished(Long currentUserId, String occasion, String style, String season, String search) {
        return outfitRepository.filterOutfits(
                "Published",
                normalize(occasion),
                normalize(style),
                normalize(season),
                normalize(search)
        ).stream().map(o -> toDto(o, currentUserId)).toList();
    }

    public List<OutfitDto> listAllAdmin(String occasion, String status, String search) {
        return outfitRepository.filterOutfits(
                normalize(status),
                normalize(occasion),
                null,
                null,
                normalize(search)
        ).stream().map(o -> OutfitDto.fromEntity(o, false)).toList();
    }

    public OutfitDto getById(Long outfitId, Long currentUserId) {
        return toDto(getEntity(outfitId), currentUserId);
    }

    public Outfit getEntity(Long outfitId) {
        return outfitRepository.findById(outfitId)
                .orElseThrow(() -> new ResourceNotFoundException("Outfit", "id", outfitId));
    }

    @Transactional
    public OutfitDto createOutfit(Long adminId, OutfitRequest req, MultipartFile imageFile) {
        User creator = userService.getEntity(adminId);
        Outfit outfit = new Outfit();
        outfit.setCreatedBy(creator);
        applyFields(outfit, req);

        if (imageFile != null && !imageFile.isEmpty()) {
            outfit.setImagePath(fileStorageService.storeImage(imageFile, "outfits"));
        } else if (req.getImagePath() != null && !req.getImagePath().isBlank()) {
            outfit.setImagePath(req.getImagePath().trim());
        } else {
            outfit.setImagePath("assets/images/outfit-blazer-chic.jpg");
        }

        return OutfitDto.fromEntity(outfitRepository.save(outfit), false);
    }

    @Transactional
    public OutfitDto updateOutfit(Long outfitId, OutfitRequest req, MultipartFile imageFile) {
        Outfit outfit = getEntity(outfitId);
        applyFields(outfit, req);

        if (imageFile != null && !imageFile.isEmpty()) {
            String old = outfit.getImagePath();
            outfit.setImagePath(fileStorageService.storeImage(imageFile, "outfits"));
            fileStorageService.deleteFile(old);
        } else if (req.getImagePath() != null && !req.getImagePath().isBlank()) {
            outfit.setImagePath(req.getImagePath().trim());
        }

        return OutfitDto.fromEntity(outfitRepository.save(outfit), false);
    }

    @Transactional
    public OutfitDto toggleFeatured(Long outfitId) {
        Outfit outfit = getEntity(outfitId);
        outfit.setFeatured(!outfit.isFeatured());
        return OutfitDto.fromEntity(outfitRepository.save(outfit), false);
    }

    @Transactional
    public void deleteOutfit(Long outfitId) {
        Outfit outfit = getEntity(outfitId);
        // Clean up dependent records safely before deleting parent outfit
        favoriteRepository.deleteByOutfitId(outfitId);
        outfitPlanRepository.deleteByOutfitId(outfitId);
        recommendationRepository.deleteByOutfitId(outfitId);
        String oldPath = outfit.getImagePath();
        outfitRepository.delete(outfit);
        fileStorageService.deleteFile(oldPath);
    }

    private OutfitDto toDto(Outfit o, Long currentUserId) {
        boolean fav = currentUserId != null && favoriteRepository.existsByUserIdAndOutfitId(currentUserId, o.getId());
        return OutfitDto.fromEntity(o, fav);
    }

    private void applyFields(Outfit o, OutfitRequest req) {
        o.setTitle(req.getTitle().trim());
        o.setOccasion(req.getOccasion().trim());
        o.setStyle(req.getStyle().trim());
        o.setSeason(req.getSeason() != null ? req.getSeason() : "All Season");
        o.setDominantColor(req.getDominantColor() != null ? req.getDominantColor() : "Beige");
        o.setPalette(req.getPalette() != null && !req.getPalette().isEmpty()
                ? String.join(",", req.getPalette())
                : "#E8DFD3,#FFFFFF,#141210");
        o.setWeatherNote(req.getWeatherNote() != null ? req.getWeatherNote() : "18°C · Mild & Clear");
        o.setMatchScore(req.getMatchScore());
        o.setFeatured(req.isFeatured());
        o.setStatus(req.getStatus() != null ? req.getStatus() : "Published");
        o.setItemsList(req.getItems() != null ? String.join(",", req.getItems()) : "");
        o.setNotes(req.getNotes());
    }

    private String normalize(String val) {
        if (val == null || val.isBlank() || val.equalsIgnoreCase("All")) {
            return null;
        }
        return val.trim();
    }
}
