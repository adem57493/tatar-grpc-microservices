package com.tatarca.learning.service;

import com.tatarca.learning.model.UserProgress;
import com.tatarca.learning.repository.UserProgressRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Kullanıcı İlerleme Servisi
 * Kullanıcının öğrenme ilerlemesini ve istatistiklerini yönetir
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserProgressService {

    private final UserProgressRepository userProgressRepository;

    /**
     * Kullanıcı ilerlemesini getir veya oluştur
     */
    public UserProgress getOrCreateProgress(String userId) {
        return userProgressRepository.findByUserId(userId)
                .orElseGet(() -> createNewProgress(userId));
    }

    /**
     * Yeni kullanıcı ilerlemesi oluştur
     */
    private UserProgress createNewProgress(String userId) {
        log.info("Yeni kullanıcı ilerlemesi oluşturuluyor: userId={}", userId);

        UserProgress progress = UserProgress.builder()
                .userId(userId)
                .totalPoints(0)
                .streakDays(0)
                .lastActivityDate(LocalDateTime.now())
                .stats(UserProgress.LearningStats.builder()
                        .wordsToday(0)
                        .quizzesCompleted(0)
                        .accuracyRate(0.0)
                        .totalReviewTimeMinutes(0)
                        .totalWordsLearned(0)
                        .totalWordsMastered(0)
                        .build())
                .build();

        return userProgressRepository.save(progress);
    }

    /**
     * Cevap kaydı
     */
    public void recordAnswer(String userId, String wordId, String word, boolean isCorrect, long responseTimeMs) {
        log.info("Cevap kaydediliyor: userId={}, wordId={}, isCorrect={}", userId, wordId, isCorrect);

        UserProgress progress = getOrCreateProgress(userId);

        // Kelime ilerlemesini bul veya oluştur
        Optional<UserProgress.WordLearning> existingWord = progress.getLearnedWords().stream()
                .filter(w -> w.getWordId().equals(wordId))
                .findFirst();

        if (existingWord.isPresent()) {
            // Mevcut kelimeyi güncelle
            UserProgress.WordLearning wordLearning = existingWord.get();
            if (isCorrect) {
                wordLearning.setCorrectCount(wordLearning.getCorrectCount() + 1);
            } else {
                wordLearning.setIncorrectCount(wordLearning.getIncorrectCount() + 1);
            }
            wordLearning.setLastReviewed(LocalDateTime.now());
            updateWordStatus(wordLearning);
        } else {
            // Yeni kelime ekle
            UserProgress.WordLearning newWord = UserProgress.WordLearning.builder()
                    .wordId(wordId)
                    .word(word)
                    .status(UserProgress.LearningStatus.NEW)
                    .correctCount(isCorrect ? 1 : 0)
                    .incorrectCount(isCorrect ? 0 : 1)
                    .firstSeen(LocalDateTime.now())
                    .lastReviewed(LocalDateTime.now())
                    .reviewInterval(1)
                    .build();
            progress.getLearnedWords().add(newWord);
        }

        // Puanı güncelle
        if (isCorrect) {
            progress.setTotalPoints(progress.getTotalPoints() + 10);
        }

        // İstatistikleri güncelle
        updateStats(progress);

        // Streak kontrolü
        updateStreak(progress);

        progress.setLastActivityDate(LocalDateTime.now());
        userProgressRepository.save(progress);
    }

    /**
     * Kelime durumunu güncelle (Spaced Repetition)
     */
    private void updateWordStatus(UserProgress.WordLearning wordLearning) {
        double accuracy = (double) wordLearning.getCorrectCount() /
                (wordLearning.getCorrectCount() + wordLearning.getIncorrectCount());

        if (accuracy >= 0.9 && wordLearning.getCorrectCount() >= 5) {
            wordLearning.setStatus(UserProgress.LearningStatus.MASTERED);
            wordLearning.setReviewInterval(30); // 30 gün sonra tekrar
        } else if (accuracy >= 0.7 && wordLearning.getCorrectCount() >= 3) {
            wordLearning.setStatus(UserProgress.LearningStatus.REVIEWING);
            wordLearning.setReviewInterval(7); // 7 gün sonra tekrar
        } else {
            wordLearning.setStatus(UserProgress.LearningStatus.LEARNING);
            wordLearning.setReviewInterval(1); // 1 gün sonra tekrar
        }

        wordLearning.setNextReviewDate(LocalDateTime.now().plusDays(wordLearning.getReviewInterval()));
    }

    /**
     * İstatistikleri güncelle
     */
    private void updateStats(UserProgress progress) {
        if (progress.getStats() == null) {
            progress.setStats(new UserProgress.LearningStats());
        }

        UserProgress.LearningStats stats = progress.getStats();

        int totalCorrect = progress.getLearnedWords().stream()
                .mapToInt(UserProgress.WordLearning::getCorrectCount)
                .sum();

        int totalIncorrect = progress.getLearnedWords().stream()
                .mapToInt(UserProgress.WordLearning::getIncorrectCount)
                .sum();

        int total = totalCorrect + totalIncorrect;
        if (total > 0) {
            stats.setAccuracyRate((double) totalCorrect / total * 100);
        }

        stats.setTotalWordsLearned(progress.getLearnedWords().size());

        long masteredCount = progress.getLearnedWords().stream()
                .filter(w -> w.getStatus() == UserProgress.LearningStatus.MASTERED)
                .count();
        stats.setTotalWordsMastered((int) masteredCount);
    }

    /**
     * Streak güncelle
     */
    private void updateStreak(UserProgress progress) {
        LocalDateTime lastActivity = progress.getLastActivityDate();
        LocalDateTime now = LocalDateTime.now();

        if (lastActivity == null) {
            progress.setStreakDays(1);
        } else {
            long daysBetween = java.time.Duration.between(lastActivity.toLocalDate().atStartOfDay(),
                    now.toLocalDate().atStartOfDay()).toDays();

            if (daysBetween == 0) {
                // Aynı gün, değişiklik yok
            } else if (daysBetween == 1) {
                // Ardışık gün, streak artır
                progress.setStreakDays(progress.getStreakDays() + 1);
            } else {
                // Streak kırıldı
                progress.setStreakDays(1);
            }
        }
    }

    /**
     * Kullanıcı ilerlemesini getir
     */
    public Optional<UserProgress> getUserProgress(String userId) {
        return userProgressRepository.findByUserId(userId);
    }

    /**
     * Kelime durumunu güncelle
     */
    public void updateWordLearningStatus(String userId, String wordId, UserProgress.LearningStatus status) {
        UserProgress progress = getOrCreateProgress(userId);

        progress.getLearnedWords().stream()
                .filter(w -> w.getWordId().equals(wordId))
                .findFirst()
                .ifPresent(w -> {
                    w.setStatus(status);
                    w.setLastReviewed(LocalDateTime.now());
                });

        userProgressRepository.save(progress);
    }
}







