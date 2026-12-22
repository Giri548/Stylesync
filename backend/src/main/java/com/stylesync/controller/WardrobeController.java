package com.stylesync.controller;

import com.stylesync.dto.common.ApiResponse;
import com.stylesync.dto.wardrobe.WardrobeItemDto;
import com.stylesync.dto.wardrobe.WardrobeItemRequest;
import com.stylesync.security.CustomUserDetails;
import com.stylesync.service.WardrobeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/wardrobe")
public class WardrobeController {

    private final WardrobeService wardrobeService;

    public WardrobeController(WardrobeService wardrobeService) {
        this.wardrobeService = wardrobeService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<WardrobeItemDto>>> listItems(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String season,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                wardrobeService.listItems(principal.getId(), categoryId, season, color, search)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WardrobeItemDto>> getItem(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(ApiResponse.ok(wardrobeService.getItem(principal.getId(), id)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<WardrobeItemDto>> createItemWithImage(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestPart("data") WardrobeItemRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        WardrobeItemDto created = wardrobeService.createItem(principal.getId(), request, image);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Wardrobe item added successfully.", created));
    }

    @PostMapping(value = "/json", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<WardrobeItemDto>> createItemJson(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody WardrobeItemRequest request
    ) {
        WardrobeItemDto created = wardrobeService.createItem(principal.getId(), request, null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Wardrobe item added successfully.", created));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<WardrobeItemDto>> updateItemJson(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long id,
            @Valid @RequestBody WardrobeItemRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Wardrobe item updated.",
                wardrobeService.updateItem(principal.getId(), id, request, null)));
    }

    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<WardrobeItemDto>> uploadItemImage(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Image uploaded successfully.",
                wardrobeService.uploadItemImage(principal.getId(), id, file)));
    }

    @PatchMapping("/{id}/wear")
    public ResponseEntity<ApiResponse<WardrobeItemDto>> logWear(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Wear logged.",
                wardrobeService.incrementWearCount(principal.getId(), id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteItem(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long id
    ) {
        wardrobeService.deleteItem(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Wardrobe item deleted.", null));
    }
}
