package com.tatarca.learning.controller;

import com.tatarca.learning.model.Quiz;
import com.tatarca.learning.model.UserProgress;
import com.tatarca.learning.service.QuizService;
import com.tatarca.learning.service.UserProgressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API Controller - Öğrenme Servisi
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/learning")
@RequiredArgsConstructor
public class LearningRestController {

    private final QuizService quizService;
    private final UserProgressService userProgressService;

    /**
     * Yeni quiz oluştur
     */
    @PostMapping("/quiz")
    public ResponseEntity<Quiz> createQuiz(@RequestBody CreateQuizRequest request) {
        log.info("REST: Quiz oluşturuluyor - userId={}", request.userId());
        
        Quiz quiz = quizService.createQuiz(
                request.userId(),
                request.quizType() != null ? request.quizType() : Quiz.QuizType.WORD_TO_MEANING,
                request.questionCount() > 0 ? request.questionCount() : 5,
                request.wordType()
        );
        
        return ResponseEntity.ok(quiz);
    }

    /**
     * Quiz getir
     */
    @GetMapping("/quiz/{quizId}")
    public ResponseEntity<Quiz> getQuiz(@PathVariable String quizId) {
        return quizService.getQuiz(quizId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Cevap gönder
     */
    @PostMapping("/quiz/{quizId}/answer")
    public ResponseEntity<QuizService.AnswerResult> submitAnswer(
            @PathVariable String quizId,
            @RequestBody SubmitAnswerRequest request
    ) {
        log.info("REST: Cevap gönderiliyor - quizId={}", quizId);
        
        QuizService.AnswerResult result = quizService.submitAnswer(
                quizId,
                request.questionId(),
                request.userId(),
                request.selectedAnswer()
        );
        
        return ResponseEntity.ok(result);
    }

    /**
     * Quiz'i tamamla
     */
    @PostMapping("/quiz/{quizId}/complete")
    public ResponseEntity<Quiz> completeQuiz(@PathVariable String quizId) {
        log.info("REST: Quiz tamamlanıyor - quizId={}", quizId);
        return ResponseEntity.ok(quizService.completeQuiz(quizId));
    }

    /**
     * Kullanıcının quiz'lerini getir
     */
    @GetMapping("/user/{userId}/quizzes")
    public ResponseEntity<List<Quiz>> getUserQuizzes(@PathVariable String userId) {
        return ResponseEntity.ok(quizService.getUserQuizzes(userId));
    }

    /**
     * Kullanıcı ilerlemesini getir
     */
    @GetMapping("/user/{userId}/progress")
    public ResponseEntity<UserProgress> getUserProgress(@PathVariable String userId) {
        return ResponseEntity.ok(userProgressService.getOrCreateProgress(userId));
    }

    /**
     * Kelime durumunu güncelle
     */
    @PutMapping("/user/{userId}/word/{wordId}/status")
    public ResponseEntity<Map<String, Object>> updateWordStatus(
            @PathVariable String userId,
            @PathVariable String wordId,
            @RequestBody UpdateWordStatusRequest request
    ) {
        userProgressService.updateWordLearningStatus(userId, wordId, request.status());
        return ResponseEntity.ok(Map.of("success", true));
    }

    // Request DTOs
    public record CreateQuizRequest(
            String userId,
            Quiz.QuizType quizType,
            int questionCount,
            String wordType
    ) {}

    public record SubmitAnswerRequest(
            String questionId,
            String userId,
            String selectedAnswer
    ) {}

    public record UpdateWordStatusRequest(
            UserProgress.LearningStatus status
    ) {}
}

