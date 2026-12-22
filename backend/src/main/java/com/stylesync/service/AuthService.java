package com.stylesync.service;

import com.stylesync.dto.auth.AuthResponse;
import com.stylesync.dto.auth.LoginRequest;
import com.stylesync.dto.auth.RegisterRequest;
import com.stylesync.dto.user.UserDto;
import com.stylesync.entity.Role;
import com.stylesync.entity.RoleName;
import com.stylesync.entity.User;
import com.stylesync.exception.ConflictException;
import com.stylesync.exception.ResourceNotFoundException;
import com.stylesync.repository.RoleRepository;
import com.stylesync.repository.UserRepository;
import com.stylesync.security.CustomUserDetails;
import com.stylesync.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final long jwtExpirationMs;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            @Value("${app.jwt.expiration-ms:86400000}") long jwtExpirationMs
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.jwtExpirationMs = jwtExpirationMs;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with email '" + email + "' already exists.");
        }

        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new ResourceNotFoundException("Role ROLE_USER is not configured."));

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setActive(true);
        user.setStylePreference(request.getStylePreference() != null ? request.getStylePreference() : "Quiet Luxury");
        user.setLocation(request.getLocation());
        user.setRoles(Set.of(userRole));
        user.setAvatarPath("assets/images/avatar-user.jpg");

        User saved = userRepository.save(user);
        CustomUserDetails details = new CustomUserDetails(saved);
        String token = jwtService.generateToken(details, saved.getId());
        return new AuthResponse(token, jwtExpirationMs, UserDto.fromEntity(saved));
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail().trim().toLowerCase(), request.getPassword())
        );

        CustomUserDetails details = (CustomUserDetails) auth.getPrincipal();
        User user = userRepository.findById(details.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", details.getId()));

        String token = jwtService.generateToken(details, user.getId());
        return new AuthResponse(token, jwtExpirationMs, UserDto.fromEntity(user));
    }

    public UserDto getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return UserDto.fromEntity(user);
    }
}
