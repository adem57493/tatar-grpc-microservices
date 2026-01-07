package com.tatarca.learning.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Kullanıcı İlerleme Entity
 * Kullanıcının öğrenme ilerlemesini ve istatistiklerini tutar
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "user_progress")
public class UserProgress {

    @Id
    private String id;

    @Indexed(unique = true)
    private String userId;

    private int totalPoints;
    private int streakDays;
    private LocalDateTime lastActivityDate;
    
    @Builder.Default
    private List<WordLearning> learnedWords = new ArrayList<>();
    
    private LearningStats stats;

    /**
     * Kelime Öğrenme Durumu
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WordLearning {
        private String wordId;
        private String word;
        private LearningStatus status;
        private int correctCount;
        private int incorrectCount;
        private LocalDateTime firstSeen;
        private LocalDateTime lastReviewed;
        private LocalDateTime nextReviewDate;
        private int reviewInterval; // Gün cinsinden
    }

    /**
     * Öğrenme İstatistikleri
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LearningStats {
        private int wordsToday;
        private int quizzesCompleted;
        private double accuracyRate;
        private int totalReviewTimeMinutes;
        private int totalWordsLearned;
        private int totalWordsMastered;
    }

    /**
     * Öğrenme Durumu
     */
    public enum LearningStatus {
        NEW,        // Yeni kelime
        LEARNING,   // Öğreniliyor
        REVIEWING,  // Tekrar ediliyor
        MASTERED    // Ezberlenmiş
    }
}







