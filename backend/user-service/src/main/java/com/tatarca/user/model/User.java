package com.tatarca.user.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * User Entity
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {

    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    @Indexed(unique = true)
    private String username;

    private String password;

    private String fullName;

    private String avatarUrl;

    private LocalDateTime createdAt;

    private LocalDateTime lastLogin;

    private boolean active;

    private UserStats stats;

    /**
     * User Statistics
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserStats {
        private int totalWordsLearned;
        private int totalQuizzesCompleted;
        private int totalPoints;
        private int currentStreak;
        private int longestStreak;
    }
}







