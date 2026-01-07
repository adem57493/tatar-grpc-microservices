package com.tatarca.user.grpc;

import com.tatarca.grpc.user.*;
import com.tatarca.user.model.User;
import com.tatarca.user.service.UserBusinessService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.time.ZoneOffset;

/**
 * gRPC User Service Implementation
 */
@Slf4j
@GrpcService
@RequiredArgsConstructor
public class UserGrpcService extends UserServiceGrpc.UserServiceImplBase {

    private final UserBusinessService userBusinessService;

    /**
     * Register new user
     */
    @Override
    public void register(RegisterRequest request, StreamObserver<AuthResponse> responseObserver) {
        log.info("gRPC: Register request - email={}, username={}", request.getEmail(), request.getUsername());

        UserBusinessService.AuthResult result = userBusinessService.register(
                request.getEmail(),
                request.getPassword(),
                request.getUsername(),
                request.getFullName()
        );

        AuthResponse.Builder responseBuilder = AuthResponse.newBuilder()
                .setSuccess(result.success())
                .setMessage(result.message());

        if (result.success()) {
            responseBuilder
                    .setAccessToken(result.accessToken())
                    .setRefreshToken(result.refreshToken())
                    .setExpiresIn(result.expiresIn())
                    .setUser(convertToProto(result.user()));
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }

    /**
     * Login user
     */
    @Override
    public void login(LoginRequest request, StreamObserver<AuthResponse> responseObserver) {
        log.info("gRPC: Login request - email={}", request.getEmail());

        UserBusinessService.AuthResult result = userBusinessService.login(
                request.getEmail(),
                request.getPassword()
        );

        AuthResponse.Builder responseBuilder = AuthResponse.newBuilder()
                .setSuccess(result.success())
                .setMessage(result.message());

        if (result.success()) {
            responseBuilder
                    .setAccessToken(result.accessToken())
                    .setRefreshToken(result.refreshToken())
                    .setExpiresIn(result.expiresIn())
                    .setUser(convertToProto(result.user()));
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }

    /**
     * Validate token
     */
    @Override
    public void validateToken(ValidateTokenRequest request, StreamObserver<ValidateTokenResponse> responseObserver) {
        log.debug("gRPC: Validate token request");

        UserBusinessService.TokenValidationResult result = userBusinessService.validateToken(request.getToken());

        ValidateTokenResponse response = ValidateTokenResponse.newBuilder()
                .setValid(result.valid())
                .setUserId(result.userId() != null ? result.userId() : "")
                .setEmail(result.email() != null ? result.email() : "")
                .setUsername(result.username() != null ? result.username() : "")
                .setExpiresAt(result.expiresAt())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * Refresh token
     */
    @Override
    public void refreshToken(RefreshTokenRequest request, StreamObserver<AuthResponse> responseObserver) {
        log.info("gRPC: Refresh token request");

        UserBusinessService.AuthResult result = userBusinessService.refreshToken(request.getRefreshToken());

        AuthResponse.Builder responseBuilder = AuthResponse.newBuilder()
                .setSuccess(result.success())
                .setMessage(result.message());

        if (result.success()) {
            responseBuilder
                    .setAccessToken(result.accessToken())
                    .setRefreshToken(result.refreshToken())
                    .setExpiresIn(result.expiresIn())
                    .setUser(convertToProto(result.user()));
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }

    /**
     * Get user profile
     */
    @Override
    public void getProfile(GetProfileRequest request, StreamObserver<UserProfile> responseObserver) {
        log.info("gRPC: Get profile request - userId={}", request.getUserId());

        userBusinessService.getProfile(request.getUserId())
                .ifPresentOrElse(
                        user -> {
                            responseObserver.onNext(convertToProto(user));
                            responseObserver.onCompleted();
                        },
                        () -> {
                            responseObserver.onError(
                                    io.grpc.Status.NOT_FOUND
                                            .withDescription("User not found")
                                            .asRuntimeException()
                            );
                        }
                );
    }

    /**
     * Update profile
     */
    @Override
    public void updateProfile(UpdateProfileRequest request, StreamObserver<UserProfile> responseObserver) {
        log.info("gRPC: Update profile request - userId={}", request.getUserId());

        userBusinessService.updateProfile(
                request.getUserId(),
                request.getUsername(),
                request.getFullName(),
                request.getAvatarUrl()
        ).ifPresentOrElse(
                user -> {
                    responseObserver.onNext(convertToProto(user));
                    responseObserver.onCompleted();
                },
                () -> {
                    responseObserver.onError(
                            io.grpc.Status.FAILED_PRECONDITION
                                    .withDescription("Failed to update profile")
                                    .asRuntimeException()
                    );
                }
        );
    }

    /**
     * Change password
     */
    @Override
    public void changePassword(ChangePasswordRequest request, StreamObserver<GenericResponse> responseObserver) {
        log.info("gRPC: Change password request - userId={}", request.getUserId());

        boolean success = userBusinessService.changePassword(
                request.getUserId(),
                request.getCurrentPassword(),
                request.getNewPassword()
        );

        GenericResponse response = GenericResponse.newBuilder()
                .setSuccess(success)
                .setMessage(success ? "Password changed successfully" : "Failed to change password")
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * Logout user
     */
    @Override
    public void logout(LogoutRequest request, StreamObserver<GenericResponse> responseObserver) {
        log.info("gRPC: Logout request - userId={}", request.getUserId());

        userBusinessService.logout(request.getUserId(), request.getToken());

        GenericResponse response = GenericResponse.newBuilder()
                .setSuccess(true)
                .setMessage("Logged out successfully")
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * Convert User to Proto UserProfile
     */
    private UserProfile convertToProto(User user) {
        UserProfile.Builder builder = UserProfile.newBuilder()
                .setId(user.getId())
                .setEmail(user.getEmail())
                .setUsername(user.getUsername())
                .setFullName(user.getFullName() != null ? user.getFullName() : "")
                .setAvatarUrl(user.getAvatarUrl() != null ? user.getAvatarUrl() : "");

        if (user.getCreatedAt() != null) {
            builder.setCreatedAt(user.getCreatedAt().toEpochSecond(ZoneOffset.UTC));
        }
        if (user.getLastLogin() != null) {
            builder.setLastLogin(user.getLastLogin().toEpochSecond(ZoneOffset.UTC));
        }

        if (user.getStats() != null) {
            builder.setStats(UserStats.newBuilder()
                    .setTotalWordsLearned(user.getStats().getTotalWordsLearned())
                    .setTotalQuizzesCompleted(user.getStats().getTotalQuizzesCompleted())
                    .setTotalPoints(user.getStats().getTotalPoints())
                    .setCurrentStreak(user.getStats().getCurrentStreak())
                    .setLongestStreak(user.getStats().getLongestStreak())
                    .build());
        }

        return builder.build();
    }
}







