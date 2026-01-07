package com.tatarca.user.service;

import com.tatarca.user.model.RefreshToken;
import com.tatarca.user.model.User;
import com.tatarca.user.repository.RefreshTokenRepository;
import com.tatarca.user.repository.UserRepository;
import com.tatarca.user.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * User Business Service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserBusinessService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Register new user
     */
    public AuthResult register(String email, String password, String username, String fullName) {
        log.info("Registering new user: email={}, username={}", email, username);

        // Check if email exists
        if (userRepository.existsByEmail(email)) {
            return AuthResult.failure("Email already exists");
        }

        // Check if username exists
        if (userRepository.existsByUsername(username)) {
            return AuthResult.failure("Username already exists");
        }

        // Create user
        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .username(username)
                .fullName(fullName)
                .createdAt(LocalDateTime.now())
                .lastLogin(LocalDateTime.now())
                .active(true)
                .stats(User.UserStats.builder()
                        .totalWordsLearned(0)
                        .totalQuizzesCompleted(0)
                        .totalPoints(0)
                        .currentStreak(0)
                        .longestStreak(0)
                        .build())
                .build();

        user = userRepository.save(user);
        log.info("User registered successfully: id={}", user.getId());

        // Generate tokens
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getUsername());
        String refreshToken = jwtService.generateRefreshToken(user.getId());

        // Save refresh token
        saveRefreshToken(user.getId(), refreshToken);

        return AuthResult.success(accessToken, refreshToken, jwtService.getAccessTokenExpirationSeconds(), user);
    }

    /**
     * Login user
     */
    public AuthResult login(String email, String password) {
        log.info("User login attempt: email={}", email);

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return AuthResult.failure("Invalid email or password");
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(password, user.getPassword())) {
            return AuthResult.failure("Invalid email or password");
        }

        if (!user.isActive()) {
            return AuthResult.failure("Account is deactivated");
        }

        // Update last login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        // Generate tokens
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getUsername());
        String refreshToken = jwtService.generateRefreshToken(user.getId());

        // Save refresh token (invalidate old one)
        refreshTokenRepository.deleteByUserId(user.getId());
        saveRefreshToken(user.getId(), refreshToken);

        log.info("User logged in successfully: id={}", user.getId());
        return AuthResult.success(accessToken, refreshToken, jwtService.getAccessTokenExpirationSeconds(), user);
    }

    /**
     * Validate token
     */
    public TokenValidationResult validateToken(String token) {
        if (!jwtService.isTokenValid(token)) {
            return new TokenValidationResult(false, null, null, null, 0);
        }

        String userId = jwtService.extractUserId(token);
        String email = jwtService.extractEmail(token);
        String username = jwtService.extractUsername(token);
        long expiresAt = jwtService.extractExpiration(token).getTime();

        return new TokenValidationResult(true, userId, email, username, expiresAt);
    }

    /**
     * Refresh token
     */
    public AuthResult refreshToken(String refreshToken) {
        log.info("Refreshing token");

        if (!jwtService.isTokenValid(refreshToken)) {
            return AuthResult.failure("Invalid refresh token");
        }

        Optional<RefreshToken> tokenOpt = refreshTokenRepository.findByToken(refreshToken);
        if (tokenOpt.isEmpty() || tokenOpt.get().isRevoked()) {
            return AuthResult.failure("Invalid refresh token");
        }

        String userId = jwtService.extractUserId(refreshToken);
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return AuthResult.failure("User not found");
        }

        User user = userOpt.get();

        // Generate new tokens
        String newAccessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getUsername());
        String newRefreshToken = jwtService.generateRefreshToken(user.getId());

        // Revoke old refresh token and save new one
        RefreshToken oldToken = tokenOpt.get();
        oldToken.setRevoked(true);
        refreshTokenRepository.save(oldToken);
        saveRefreshToken(user.getId(), newRefreshToken);

        return AuthResult.success(newAccessToken, newRefreshToken, jwtService.getAccessTokenExpirationSeconds(), user);
    }

    /**
     * Get user profile
     */
    public Optional<User> getProfile(String userId) {
        return userRepository.findById(userId);
    }

    /**
     * Update profile
     */
    public Optional<User> updateProfile(String userId, String username, String fullName, String avatarUrl) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();

        if (username != null && !username.isEmpty() && !username.equals(user.getUsername())) {
            if (userRepository.existsByUsername(username)) {
                return Optional.empty();
            }
            user.setUsername(username);
        }

        if (fullName != null && !fullName.isEmpty()) {
            user.setFullName(fullName);
        }

        if (avatarUrl != null) {
            user.setAvatarUrl(avatarUrl);
        }

        return Optional.of(userRepository.save(user));
    }

    /**
     * Change password
     */
    public boolean changePassword(String userId, String currentPassword, String newPassword) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return false;
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            return false;
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }

    /**
     * Logout user
     */
    public void logout(String userId, String token) {
        refreshTokenRepository.deleteByUserId(userId);
    }

    /**
     * Save refresh token
     */
    private void saveRefreshToken(String userId, String token) {
        RefreshToken refreshToken = RefreshToken.builder()
                .userId(userId)
                .token(token)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusDays(7))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);
    }

    /**
     * Auth Result
     */
    public record AuthResult(
            boolean success,
            String message,
            String accessToken,
            String refreshToken,
            long expiresIn,
            User user
    ) {
        public static AuthResult success(String accessToken, String refreshToken, long expiresIn, User user) {
            return new AuthResult(true, "Success", accessToken, refreshToken, expiresIn, user);
        }

        public static AuthResult failure(String message) {
            return new AuthResult(false, message, null, null, 0, null);
        }
    }

    /**
     * Token Validation Result
     */
    public record TokenValidationResult(
            boolean valid,
            String userId,
            String email,
            String username,
            long expiresAt
    ) {}
}







