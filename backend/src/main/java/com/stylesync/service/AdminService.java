package com.stylesync.service;

import com.stylesync.dto.admin.AdminDashboardDto;
import com.stylesync.dto.recommendation.RecommendationDto;
import com.stylesync.dto.user.AdminCreateUserRequest;
import com.stylesync.dto.user.AdminUpdateUserRequest;
import com.stylesync.dto.user.UserDto;
import com.stylesync.entity.Role;
import com.stylesync.entity.RoleName;
import com.stylesync.entity.User;
import com.stylesync.exception.ConflictException;
import com.stylesync.exception.ResourceNotFoundException;
import com.stylesync.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final OutfitRepository outfitRepository;
    private final CategoryRepository categoryRepository;
    private final WardrobeItemRepository wardrobeRepository;
    private final OutfitRecommendationRepository recommendationRepository;
    private final OutfitPlanRepository planRepository;
    private final FavoriteRepository favoriteRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            OutfitRepository outfitRepository,
            CategoryRepository categoryRepository,
            WardrobeItemRepository wardrobeRepository,
            OutfitRecommendationRepository recommendationRepository,
            OutfitPlanRepository planRepository,
            FavoriteRepository favoriteRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.outfitRepository = outfitRepository;
        this.categoryRepository = categoryRepository;
        this.wardrobeRepository = wardrobeRepository;
        this.recommendationRepository = recommendationRepository;
        this.planRepository = planRepository;
        this.favoriteRepository = favoriteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AdminDashboardDto getDashboardStats() {
        AdminDashboardDto dto = new AdminDashboardDto();
        dto.setTotalUsers(userRepository.count());
        dto.setActiveUsers(userRepository.countByActiveTrue());
        dto.setTotalOutfits(outfitRepository.count());
        dto.setFeaturedOutfits(outfitRepository.countByFeaturedTrue());
        dto.setTotalCategories(categoryRepository.count());
        dto.setTotalWardrobeItems(wardrobeRepository.count());
        dto.setTotalRecommendations(recommendationRepository.count());
        dto.setTotalPlans(planRepository.count());
        dto.setTotalFavorites(favoriteRepository.count());

        dto.setOutfitsByOccasion(toCountMap(outfitRepository.countGroupedByOccasion()));
        dto.setOutfitsByStyle(toCountMap(outfitRepository.countGroupedByStyle()));
        dto.setWardrobeByCategory(toCountMap(wardrobeRepository.countGroupedByCategory()));
        dto.setRecentUsers(userRepository.findTop5ByOrderByCreatedAtDesc().stream().map(UserDto::fromEntity).toList());
        dto.setRecentRecommendations(recommendationRepository.findTop20ByOrderByCreatedAtDesc().stream()
                .map(r -> RecommendationDto.fromEntity(r, false))
                .toList());
        return dto;
    }

    public List<UserDto> listUsers(String search, String roleFilter, Boolean active) {
        String q = (search == null || search.isBlank()) ? null : search.trim();
        return userRepository.searchUsers(q, active).stream()
                .filter(u -> {
                    if (roleFilter == null || roleFilter.isBlank() || roleFilter.equalsIgnoreCase("All")) {
                        return true;
                    }
                    String target = roleFilter.toUpperCase().startsWith("ROLE_")
                            ? roleFilter.toUpperCase()
                            : "ROLE_" + roleFilter.toUpperCase();
                    return u.getRoles().stream().anyMatch(r -> r.getName().name().equals(target));
                })
                .map(UserDto::fromEntity)
                .toList();
    }

    @Transactional
    public UserDto createUser(AdminCreateUserRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email '" + email + "' is already registered.");
        }

        Role role = resolveRole(req.getRole());
        User user = new User();
        user.setFullName(req.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.getPassword() != null ? req.getPassword() : "password123"));
        user.setActive(req.getActive() == null || req.getActive());
        user.setLocation(req.getLocation());
        user.setStylePreference(req.getStylePreference() != null ? req.getStylePreference() : "Minimalist");
        user.setRoles(new HashSet<>(Set.of(role)));
        user.setAvatarPath("assets/images/avatar-user.jpg");

        return UserDto.fromEntity(userRepository.save(user));
    }

    @Transactional
    public UserDto updateUser(Long id, AdminUpdateUserRequest req) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (req.getFullName() != null && !req.getFullName().isBlank()) user.setFullName(req.getFullName().trim());
        if (req.getLocation() != null) user.setLocation(req.getLocation().trim());
        if (req.getStylePreference() != null) user.setStylePreference(req.getStylePreference());
        if (req.getActive() != null) user.setActive(req.getActive());
        if (req.getRole() != null && !req.getRole().isBlank()) {
            Role role = resolveRole(req.getRole());
            user.setRoles(new HashSet<>(Set.of(role)));
        }
        return UserDto.fromEntity(userRepository.save(user));
    }

    @Transactional
    public UserDto toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        user.setActive(!user.isActive());
        return UserDto.fromEntity(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        userRepository.delete(user);
    }

    public List<RecommendationDto> listRecentRecommendations() {
        return recommendationRepository.findTop20ByOrderByCreatedAtDesc().stream()
                .map(r -> RecommendationDto.fromEntity(r, false))
                .toList();
    }

    private Role resolveRole(String roleInput) {
        RoleName name = (roleInput != null && roleInput.toUpperCase().contains("ADMIN"))
                ? RoleName.ROLE_ADMIN
                : RoleName.ROLE_USER;
        return roleRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Role " + name + " not found."));
    }

    private Map<String, Long> toCountMap(List<Object[]> rows) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Object[] row : rows) {
            map.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        return map;
    }
}
