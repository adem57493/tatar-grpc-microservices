package com.tatarca.learning.grpc;

import com.tatarca.grpc.dictionary.WordEntry;
import com.tatarca.grpc.learning.*;
import com.tatarca.learning.client.DictionaryGrpcClient;
import com.tatarca.learning.model.Quiz;
import com.tatarca.learning.model.UserProgress;
import com.tatarca.learning.service.QuizService;
import com.tatarca.learning.service.UserProgressService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.time.LocalDate;
import java.util.List;

/**
 * gRPC Öğrenme Servisi Implementasyonu
 */
@Slf4j
@GrpcService
@RequiredArgsConstructor
public class LearningGrpcService extends LearningServiceGrpc.LearningServiceImplBase {

    private final QuizService quizService;
    private final UserProgressService userProgressService;
    private final DictionaryGrpcClient dictionaryClient;

    /**
     * Quiz oluştur
     */
    @Override
    public void createQuiz(CreateQuizRequest request, StreamObserver<QuizResponse> responseObserver) {
        log.info("gRPC: Quiz oluşturuluyor - userId={}, type={}", request.getUserId(), request.getQuizType());

        Quiz.QuizType quizType = switch (request.getQuizType()) {
            case WORD_TO_MEANING -> Quiz.QuizType.WORD_TO_MEANING;
            case MEANING_TO_WORD -> Quiz.QuizType.MEANING_TO_WORD;
            case FILL_IN_BLANK -> Quiz.QuizType.FILL_IN_BLANK;
            default -> Quiz.QuizType.MULTIPLE_CHOICE;
        };

        Quiz quiz = quizService.createQuiz(
                request.getUserId(),
                quizType,
                request.getQuestionCount() > 0 ? request.getQuestionCount() : 5,
                request.getWordType()
        );

        QuizResponse response = convertQuizToProto(quiz);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * Cevap gönder
     */
    @Override
    public void submitAnswer(SubmitAnswerRequest request, StreamObserver<SubmitAnswerResponse> responseObserver) {
        log.info("gRPC: Cevap gönderiliyor - quizId={}, questionId={}", request.getQuizId(), request.getQuestionId());

        QuizService.AnswerResult result = quizService.submitAnswer(
                request.getQuizId(),
                request.getQuestionId(),
                request.getUserId(),
                request.getSelectedAnswer()
        );

        SubmitAnswerResponse response = SubmitAnswerResponse.newBuilder()
                .setIsCorrect(result.isCorrect())
                .setCorrectAnswer(result.correctAnswer())
                .setExplanation(result.explanation())
                .setPointsEarned(result.pointsEarned())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * İlerlemeyi kaydet
     */
    @Override
    public void saveProgress(SaveProgressRequest request, StreamObserver<SaveProgressResponse> responseObserver) {
        log.info("gRPC: İlerleme kaydediliyor - userId={}, wordId={}", request.getUserId(), request.getWordId());

        userProgressService.recordAnswer(
                request.getUserId(),
                request.getWordId(),
                "",
                request.getIsCorrect(),
                request.getResponseTimeMs()
        );

        UserProgress progress = userProgressService.getOrCreateProgress(request.getUserId());

        SaveProgressResponse response = SaveProgressResponse.newBuilder()
                .setSuccess(true)
                .setTotalPoints(progress.getTotalPoints())
                .setStreakDays(progress.getStreakDays())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * Kullanıcı ilerlemesini getir
     */
    @Override
    public void getUserProgress(GetUserProgressRequest request, StreamObserver<UserProgressResponse> responseObserver) {
        log.info("gRPC: Kullanıcı ilerlemesi getiriliyor - userId={}", request.getUserId());

        UserProgress progress = userProgressService.getOrCreateProgress(request.getUserId());

        UserProgressResponse.Builder responseBuilder = UserProgressResponse.newBuilder()
                .setUserId(progress.getUserId())
                .setTotalWordsLearned(progress.getLearnedWords().size())
                .setTotalPoints(progress.getTotalPoints())
                .setStreakDays(progress.getStreakDays());

        // Kelime ilerlemelerini ekle
        for (UserProgress.WordLearning word : progress.getLearnedWords()) {
            WordProgress wordProgress = WordProgress.newBuilder()
                    .setWordId(word.getWordId())
                    .setWord(word.getWord() != null ? word.getWord() : "")
                    .setStatus(convertStatus(word.getStatus()))
                    .setCorrectCount(word.getCorrectCount())
                    .setIncorrectCount(word.getIncorrectCount())
                    .build();
            responseBuilder.addWordProgress(wordProgress);
        }

        // İstatistikleri ekle
        if (progress.getStats() != null) {
            LearningStats stats = LearningStats.newBuilder()
                    .setWordsToday(progress.getStats().getWordsToday())
                    .setQuizzesCompleted(progress.getStats().getQuizzesCompleted())
                    .setAccuracyRate(progress.getStats().getAccuracyRate())
                    .setTotalReviewTimeMinutes(progress.getStats().getTotalReviewTimeMinutes())
                    .build();
            responseBuilder.setStats(stats);
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }

    /**
     * Günlük kelimeler
     */
    @Override
    public void getDailyWords(GetDailyWordsRequest request, StreamObserver<DailyWordsResponse> responseObserver) {
        log.info("gRPC: Günlük kelimeler getiriliyor - userId={}", request.getUserId());

        List<WordEntry> words = dictionaryClient.getRandomWords(
                request.getCount() > 0 ? request.getCount() : 5
        );

        DailyWordsResponse response = DailyWordsResponse.newBuilder()
                .addAllWords(words)
                .setDate(LocalDate.now().toString())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * Kelime durumunu güncelle
     */
    @Override
    public void updateWordStatus(UpdateWordStatusRequest request, StreamObserver<UpdateWordStatusResponse> responseObserver) {
        log.info("gRPC: Kelime durumu güncelleniyor - userId={}, wordId={}", request.getUserId(), request.getWordId());

        UserProgress.LearningStatus status = switch (request.getStatus()) {
            case NEW -> UserProgress.LearningStatus.NEW;
            case LEARNING -> UserProgress.LearningStatus.LEARNING;
            case REVIEWING -> UserProgress.LearningStatus.REVIEWING;
            case MASTERED -> UserProgress.LearningStatus.MASTERED;
            default -> UserProgress.LearningStatus.NEW;
        };

        userProgressService.updateWordLearningStatus(request.getUserId(), request.getWordId(), status);

        UpdateWordStatusResponse response = UpdateWordStatusResponse.newBuilder()
                .setSuccess(true)
                .setNewStatus(request.getStatus())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * Quiz'i Proto'ya dönüştür
     */
    private QuizResponse convertQuizToProto(Quiz quiz) {
        QuizResponse.Builder responseBuilder = QuizResponse.newBuilder()
                .setQuizId(quiz.getId())
                .setQuizType(convertQuizType(quiz.getQuizType()));

        for (Quiz.Question question : quiz.getQuestions()) {
            QuizQuestion.Builder questionBuilder = QuizQuestion.newBuilder()
                    .setQuestionId(question.getId())
                    .setQuestionText(question.getQuestionText())
                    .setCorrectWordId(question.getWordId() != null ? question.getWordId() : "");

            for (Quiz.Option option : question.getOptions()) {
                QuizOption protoOption = QuizOption.newBuilder()
                        .setOptionId(option.getId())
                        .setOptionText(option.getText())
                        .build();
                questionBuilder.addOptions(protoOption);
            }

            responseBuilder.addQuestions(questionBuilder.build());
        }

        return responseBuilder.build();
    }

    /**
     * Quiz tipini dönüştür
     */
    private QuizType convertQuizType(Quiz.QuizType type) {
        return switch (type) {
            case WORD_TO_MEANING -> QuizType.WORD_TO_MEANING;
            case MEANING_TO_WORD -> QuizType.MEANING_TO_WORD;
            case FILL_IN_BLANK -> QuizType.FILL_IN_BLANK;
            case MULTIPLE_CHOICE -> QuizType.MULTIPLE_CHOICE;
        };
    }

    /**
     * Öğrenme durumunu dönüştür
     */
    private LearningStatus convertStatus(UserProgress.LearningStatus status) {
        return switch (status) {
            case NEW -> LearningStatus.NEW;
            case LEARNING -> LearningStatus.LEARNING;
            case REVIEWING -> LearningStatus.REVIEWING;
            case MASTERED -> LearningStatus.MASTERED;
        };
    }
}







