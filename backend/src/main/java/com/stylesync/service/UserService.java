package com.stylesync.service;

import com.stylesync.dto.user.ChangePasswordRequest;
import com.stylesync.dto.user.UpdateProfileRequest;
import com.stylesync.dto.user.UserDto;
import com.stylesync.entity.User;
import com.stylesync.exception.BadRequestException;
import com.stylesync.exception.ResourceNotFoundException;
import com.stylesync.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            FileStorageService fileStorageService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorageService = fileStorageService;
    }

    public User getEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    public UserDto getProfile(Long userId) {
        return UserDto.fromEntity(getEntity(userId));
    }

    @Transactional
    public UserDto updateProfile(Long userId, UpdateProfileRequest req) {
        User user = getEntity(userId);
        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            user.setFullName(req.getFullName().trim());
        }
        if (req.getLocation() != null) user.setLocation(req.getLocation().trim());
        if (req.getBio() != null) user.setBio(req.getBio().trim());
        if (req.getStylePreference() != null) user.setStylePreference(req.getStylePreference());
        if (req.getBodyShape() != null) user.setBodyShape(req.getBodyShape());
        if (req.getPreferredPalette() != null) {
            user.setPreferredPalette(String.join(",", req.getPreferredPalette()));
        }
        if (req.getSizeTop() != null) user.setSizeTop(req.getSizeTop().trim());
        if (req.getSizeBottom() != null) user.setSizeBottom(req.getSizeBottom().trim());
        if (req.getSizeShoe() != null) user.setSizeShoe(req.getSizeShoe().trim());
        if (req.getNotifyDailyLook() != null) user.setNotifyDailyLook(req.getNotifyDailyLook());
        if (req.getNotifyWeatherAlerts() != null) user.setNotifyWeatherAlerts(req.getNotifyWeatherAlerts());
        if (req.getNotifyWeeklyDigest() != null) user.setNotifyWeeklyDigest(req.getNotifyWeeklyDigest());
        if (req.getNotifyNewCollections() != null) user.setNotifyNewCollections(req.getNotifyNewCollections());

        return UserDto.fromEntity(userRepository.save(user));
    }

    @Transactional
    public UserDto uploadAvatar(Long userId, MultipartFile file) {
        User user = getEntity(userId);
        String oldPath = user.getAvatarPath();
        String newPath = fileStorageService.storeImage(file, "avatars");
        user.setAvatarPath(newPath);
        User saved = userRepository.save(user);
        fileStorageService.deleteFile(oldPath);
        return UserDto.fromEntity(saved);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest req) {
        User user = getEntity(userId);
        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect.");
        }
        if (req.getCurrentPassword().equals(req.getNewPassword())) {
            throw new BadRequestException("New password must be different from your current password.");
        }
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
    }
}
