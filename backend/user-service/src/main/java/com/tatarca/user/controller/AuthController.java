package com.tatarca.user.controller;

import com.tatarca.user.model.User;
import com.tatarca.user.service.UserBusinessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST API Controller for Authentication
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserBusinessService userBusinessService;

    /**
     * Register new user
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        log.info("REST: Register request - email={}", request.email());

        UserBusinessService.AuthResult result = userBusinessService.register(
                request.email(),
                request.password(),
                request.username(),
                request.fullName()
        );

        if (!result.success()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", result.message()
            ));
        }

        return ResponseEntity.ok(convertToResponse(result));
    }

    /**
     * Login user
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        log.info("REST: Login request - email={}", request.email());

        UserBusinessService.AuthResult result = userBusinessService.login(
                request.email(),
                request.password()
        );

        if (!result.success()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", result.message()
            ));
        }

        return ResponseEntity.ok(convertToResponse(result));
    }

    /**
     * Validate token
     */
    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestBody ValidateRequest request) {
        UserBusinessService.TokenValidationResult result = userBusinessService.validateToken(request.token());

        return ResponseEntity.ok(Map.of(
                "valid", result.valid(),
                "userId", result.userId() != null ? result.userId() : "",
                "email", result.email() != null ? result.email() : "",
                "username", result.username() != null ? result.username() : "",
                "expiresAt", result.expiresAt()
        ));
    }

    /**
     * Refresh token
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshRequest request) {
        log.info("REST: Refresh token request");

        UserBusinessService.AuthResult result = userBusinessService.refreshToken(request.refreshToken());

        if (!result.success()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", result.message()
            ));
        }

        return ResponseEntity.ok(convertToResponse(result));
    }

    /**
     * Get current user profile
     */
    @GetMapping("/me")
    public ResponseEntity<?> getProfile(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        UserBusinessService.TokenValidationResult validation = userBusinessService.validateToken(token);

        if (!validation.valid()) {
            return ResponseEntity.status(401).body(Map.of(
                    "success", false,
                    "message", "Invalid token"
            ));
        }

        return userBusinessService.getProfile(validation.userId())
                .map(user -> ResponseEntity.ok(convertUserToMap(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update profile
     */
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody UpdateProfileRequest request
    ) {
        String token = authHeader.replace("Bearer ", "");
        UserBusinessService.TokenValidationResult validation = userBusinessService.validateToken(token);

        if (!validation.valid()) {
            return ResponseEntity.status(401).body(Map.of(
                    "success", false,
                    "message", "Invalid token"
            ));
        }

        return userBusinessService.updateProfile(
                validation.userId(),
                request.username(),
                request.fullName(),
                request.avatarUrl()
        ).map(user -> ResponseEntity.ok(convertUserToMap(user)))
                .orElse(ResponseEntity.badRequest().build());
    }

    /**
     * Change password
     */
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody ChangePasswordRequest request
    ) {
        String token = authHeader.replace("Bearer ", "");
        UserBusinessService.TokenValidationResult validation = userBusinessService.validateToken(token);

        if (!validation.valid()) {
            return ResponseEntity.status(401).body(Map.of(
                    "success", false,
                    "message", "Invalid token"
            ));
        }

        boolean success = userBusinessService.changePassword(
                validation.userId(),
                request.currentPassword(),
                request.newPassword()
        );

        return ResponseEntity.ok(Map.of(
                "success", success,
                "message", success ? "Password changed successfully" : "Failed to change password"
        ));
    }

    /**
     * Logout
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        UserBusinessService.TokenValidationResult validation = userBusinessService.validateToken(token);

        if (validation.valid()) {
            userBusinessService.logout(validation.userId(), token);
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Logged out successfully"
        ));
    }

    // Helper methods
    private Map<String, Object> convertToResponse(UserBusinessService.AuthResult result) {
        return Map.of(
                "success", result.success(),
                "message", result.message(),
                "accessToken", result.accessToken(),
                "refreshToken", result.refreshToken(),
                "expiresIn", result.expiresIn(),
                "user", convertUserToMap(result.user())
        );
    }

    private Map<String, Object> convertUserToMap(User user) {
        return Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "username", user.getUsername(),
                "fullName", user.getFullName() != null ? user.getFullName() : "",
                "avatarUrl", user.getAvatarUrl() != null ? user.getAvatarUrl() : "",
                "stats", user.getStats() != null ? Map.of(
                        "totalWordsLearned", user.getStats().getTotalWordsLearned(),
                        "totalQuizzesCompleted", user.getStats().getTotalQuizzesCompleted(),
                        "totalPoints", user.getStats().getTotalPoints(),
                        "currentStreak", user.getStats().getCurrentStreak(),
                        "longestStreak", user.getStats().getLongestStreak()
                ) : Map.of()
        );
    }

    // Request DTOs
    public record RegisterRequest(String email, String password, String username, String fullName) {}
    public record LoginRequest(String email, String password) {}
    public record ValidateRequest(String token) {}
    public record RefreshRequest(String refreshToken) {}
    public record UpdateProfileRequest(String username, String fullName, String avatarUrl) {}
    public record ChangePasswordRequest(String currentPassword, String newPassword) {}
}







