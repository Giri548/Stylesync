package com.stylesync.controller;

import com.stylesync.dto.admin.AdminDashboardDto;
import com.stylesync.dto.category.CategoryDto;
import com.stylesync.dto.category.CategoryRequest;
import com.stylesync.dto.common.ApiResponse;
import com.stylesync.dto.outfit.OutfitDto;
import com.stylesync.dto.outfit.OutfitRequest;
import com.stylesync.dto.recommendation.RecommendationDto;
import com.stylesync.dto.user.AdminCreateUserRequest;
import com.stylesync.dto.user.AdminUpdateUserRequest;
import com.stylesync.dto.user.UserDto;
import com.stylesync.security.CustomUserDetails;
import com.stylesync.service.AdminService;
import com.stylesync.service.CategoryService;
import com.stylesync.service.OutfitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final CategoryService categoryService;
    private final OutfitService outfitService;

    public AdminController(AdminService adminService, CategoryService categoryService, OutfitService outfitService) {
        this.adminService = adminService;
        this.categoryService = categoryService;
        this.outfitService = outfitService;
    }

    // --- Dashboard & Analytics ---
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminDashboardDto>> dashboard() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getDashboardStats()));
    }

    @GetMapping("/recommendations")
    public ResponseEntity<ApiResponse<List<RecommendationDto>>> recommendationActivity() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listRecentRecommendations()));
    }

    // --- User Management ---
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserDto>>> listUsers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean active
    ) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listUsers(search, role, active)));
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserDto>> createUser(@Valid @RequestBody AdminCreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("User created successfully.", adminService.createUser(request)));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserDto>> updateUser(
            @PathVariable Long id,
            @RequestBody AdminUpdateUserRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("User updated.", adminService.updateUser(id, request)));
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<UserDto>> toggleUserStatus(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("User status updated.", adminService.toggleUserStatus(id)));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.ok("User deleted.", null));
    }

    // --- Category Management ---
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategoryDto>>> listCategories() {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.listAllCategories()));
    }

    @PostMapping("/categories")
    public ResponseEntity<ApiResponse<CategoryDto>> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Category created.", categoryService.createCategory(request)));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<CategoryDto>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Category updated.", categoryService.updateCategory(id, request)));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.ok("Category deleted.", null));
    }

    // --- Outfit Management ---
    @GetMapping("/outfits")
    public ResponseEntity<ApiResponse<List<OutfitDto>>> listOutfits(
            @RequestParam(required = false) String occasion,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(ApiResponse.ok(outfitService.listAllAdmin(occasion, status, search)));
    }

    @PostMapping(value = "/outfits", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<OutfitDto>> createOutfitMultipart(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestPart("data") OutfitRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Outfit created.", outfitService.createOutfit(principal.getId(), request, image)));
    }

    @PostMapping(value = "/outfits/json", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<OutfitDto>> createOutfitJson(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody OutfitRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Outfit created.", outfitService.createOutfit(principal.getId(), request, null)));
    }

    @PutMapping(value = "/outfits/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<OutfitDto>> updateOutfitJson(
            @PathVariable Long id,
            @Valid @RequestBody OutfitRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Outfit updated.", outfitService.updateOutfit(id, request, null)));
    }

    @PatchMapping("/outfits/{id}/featured")
    public ResponseEntity<ApiResponse<OutfitDto>> toggleFeatured(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Featured status updated.", outfitService.toggleFeatured(id)));
    }

    @DeleteMapping("/outfits/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteOutfit(@PathVariable Long id) {
        outfitService.deleteOutfit(id);
        return ResponseEntity.ok(ApiResponse.ok("Outfit deleted.", null));
    }
}
