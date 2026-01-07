package com.tatarca.learning.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Quiz Entity
 * Oluşturulan quizleri ve sonuçlarını tutar
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "quizzes")
public class Quiz {

    @Id
    private String id;

    private String userId;
    private QuizType quizType;
    private List<Question> questions;
    private QuizStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private int score;
    private int totalQuestions;
    private int correctAnswers;

    /**
     * Quiz Tipi
     */
    public enum QuizType {
        WORD_TO_MEANING,    // Kelimeden anlama
        MEANING_TO_WORD,    // Anlamdan kelimeye
        FILL_IN_BLANK,      // Boşluk doldurma
        MULTIPLE_CHOICE     // Çoktan seçmeli
    }

    /**
     * Quiz Durumu
     */
    public enum QuizStatus {
        IN_PROGRESS,
        COMPLETED,
        ABANDONED
    }

    /**
     * Quiz Sorusu
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Question {
        private String id;
        private String questionText;
        private String wordId;
        private String word;
        private List<Option> options;
        private String correctAnswer;
        private String userAnswer;
        private boolean isCorrect;
        private long responseTimeMs;
    }

    /**
     * Soru Seçeneği
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Option {
        private String id;
        private String text;
    }
}







