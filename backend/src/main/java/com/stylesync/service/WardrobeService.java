package com.stylesync.service;

import com.stylesync.dto.wardrobe.WardrobeItemDto;
import com.stylesync.dto.wardrobe.WardrobeItemRequest;
import com.stylesync.entity.Category;
import com.stylesync.entity.User;
import com.stylesync.entity.WardrobeItem;
import com.stylesync.exception.ResourceNotFoundException;
import com.stylesync.repository.WardrobeItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WardrobeService {

    private final WardrobeItemRepository wardrobeRepo;
    private final UserService userService;
    private final CategoryService categoryService;
    private final FileStorageService fileStorageService;

    public WardrobeService(
            WardrobeItemRepository wardrobeRepo,
            UserService userService,
            CategoryService categoryService,
            FileStorageService fileStorageService
    ) {
        this.wardrobeRepo = wardrobeRepo;
        this.userService = userService;
        this.categoryService = categoryService;
        this.fileStorageService = fileStorageService;
    }

    public List<WardrobeItemDto> listItems(Long userId, Long categoryId, String season, String color, String search) {
        String s = normalize(season);
        String c = normalize(color);
        String q = normalize(search);
        return wardrobeRepo.filterItems(userId, categoryId, s, c, q).stream()
                .map(WardrobeItemDto::fromEntity)
                .toList();
    }

    public WardrobeItemDto getItem(Long userId, Long itemId) {
        WardrobeItem item = findOwnedItem(userId, itemId);
        return WardrobeItemDto.fromEntity(item);
    }

    @Transactional
    public WardrobeItemDto createItem(Long userId, WardrobeItemRequest req, MultipartFile imageFile) {
        User user = userService.getEntity(userId);
        Category category = categoryService.getEntity(req.getCategoryId());

        WardrobeItem item = new WardrobeItem();
        item.setUser(user);
        item.setCategory(category);
        applyFields(item, req);

        if (imageFile != null && !imageFile.isEmpty()) {
            item.setImagePath(fileStorageService.storeImage(imageFile, "wardrobe"));
        } else if (req.getImagePath() != null && !req.getImagePath().isBlank()) {
            item.setImagePath(req.getImagePath().trim());
        } else {
            item.setImagePath("assets/images/wardrobe-silk-blouse.jpg");
        }

        return WardrobeItemDto.fromEntity(wardrobeRepo.save(item));
    }

    @Transactional
    public WardrobeItemDto updateItem(Long userId, Long itemId, WardrobeItemRequest req, MultipartFile imageFile) {
        WardrobeItem item = findOwnedItem(userId, itemId);
        if (req.getCategoryId() != null) {
            item.setCategory(categoryService.getEntity(req.getCategoryId()));
        }
        applyFields(item, req);

        if (imageFile != null && !imageFile.isEmpty()) {
            String old = item.getImagePath();
            item.setImagePath(fileStorageService.storeImage(imageFile, "wardrobe"));
            fileStorageService.deleteFile(old);
        } else if (req.getImagePath() != null && !req.getImagePath().isBlank()) {
            item.setImagePath(req.getImagePath().trim());
        }

        return WardrobeItemDto.fromEntity(wardrobeRepo.save(item));
    }

    @Transactional
    public WardrobeItemDto uploadItemImage(Long userId, Long itemId, MultipartFile file) {
        WardrobeItem item = findOwnedItem(userId, itemId);
        String old = item.getImagePath();
        item.setImagePath(fileStorageService.storeImage(file, "wardrobe"));
        WardrobeItem saved = wardrobeRepo.save(item);
        fileStorageService.deleteFile(old);
        return WardrobeItemDto.fromEntity(saved);
    }

    @Transactional
    public WardrobeItemDto incrementWearCount(Long userId, Long itemId) {
        WardrobeItem item = findOwnedItem(userId, itemId);
        item.setWearCount(item.getWearCount() + 1);
        return WardrobeItemDto.fromEntity(wardrobeRepo.save(item));
    }

    @Transactional
    public void deleteItem(Long userId, Long itemId) {
        WardrobeItem item = findOwnedItem(userId, itemId);
        String oldPath = item.getImagePath();
        wardrobeRepo.delete(item);
        fileStorageService.deleteFile(oldPath);
    }

    private WardrobeItem findOwnedItem(Long userId, Long itemId) {
        return wardrobeRepo.findByIdAndUserId(itemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wardrobe item", "id", itemId));
    }

    private void applyFields(WardrobeItem item, WardrobeItemRequest req) {
        item.setName(req.getName().trim());
        item.setBrand(req.getBrand() != null ? req.getBrand().trim() : null);
        item.setColor(req.getColor().trim());
        item.setColorHex(req.getColorHex() != null ? req.getColorHex() : "#D8C8B2");
        item.setSeason(req.getSeason() != null ? req.getSeason() : "All Season");
        item.setOccasion(req.getOccasion() != null ? req.getOccasion() : "Casual");
        item.setSize(req.getSize());
        item.setPrice(req.getPrice() != null ? req.getPrice() : BigDecimal.ZERO);
        item.setNotes(req.getNotes());
    }

    private String normalize(String val) {
        if (val == null || val.isBlank() || val.equalsIgnoreCase("All")) {
            return null;
        }
        return val.trim();
    }
}
