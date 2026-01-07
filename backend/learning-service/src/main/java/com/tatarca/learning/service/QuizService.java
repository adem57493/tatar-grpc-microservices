package com.tatarca.learning.service;

import com.tatarca.grpc.dictionary.WordEntry;
import com.tatarca.learning.client.DictionaryGrpcClient;
import com.tatarca.learning.model.Quiz;
import com.tatarca.learning.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Quiz Servisi
 * Quiz oluşturma ve değerlendirme işlemlerini yönetir
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuizService {

    private final DictionaryGrpcClient dictionaryClient;
    private final QuizRepository quizRepository;
    private final UserProgressService userProgressService;
    private final Random random = new Random();

    /**
     * Yeni quiz oluştur
     */
    public Quiz createQuiz(String userId, Quiz.QuizType quizType, int questionCount, String wordType) {
        log.info("Quiz oluşturuluyor: userId={}, type={}, count={}", userId, quizType, questionCount);

        // Rastgele kelimeler al
        List<WordEntry> words = dictionaryClient.getRandomWords(questionCount * 4); // Seçenekler için fazla al

        if (words.size() < questionCount) {
            log.warn("Yeterli kelime bulunamadı: istenen={}, bulunan={}", questionCount, words.size());
            questionCount = words.size();
        }

        // Quiz sorularını oluştur
        List<Quiz.Question> questions = new ArrayList<>();
        List<WordEntry> questionWords = words.subList(0, Math.min(questionCount, words.size()));
        List<WordEntry> optionPool = new ArrayList<>(words);

        for (WordEntry word : questionWords) {
            Quiz.Question question = createQuestion(word, quizType, optionPool);
            questions.add(question);
        }

        // Quiz'i kaydet
        Quiz quiz = Quiz.builder()
                .id(UUID.randomUUID().toString())
                .userId(userId)
                .quizType(quizType)
                .questions(questions)
                .status(Quiz.QuizStatus.IN_PROGRESS)
                .createdAt(LocalDateTime.now())
                .totalQuestions(questions.size())
                .build();

        return quizRepository.save(quiz);
    }

    /**
     * Tek bir soru oluştur
     */
    private Quiz.Question createQuestion(WordEntry word, Quiz.QuizType quizType, List<WordEntry> optionPool) {
        String questionText;
        String correctAnswer;
        List<Quiz.Option> options = new ArrayList<>();

        // Ana anlam
        String meaning = word.getSensesCount() > 0 && word.getSenses(0).getGlossesCount() > 0
                ? word.getSenses(0).getGlosses(0)
                : "Unknown";

        switch (quizType) {
            case WORD_TO_MEANING:
                questionText = "'" + word.getWord() + "' kelimesinin İngilizce anlamı nedir?";
                correctAnswer = meaning;
                options = generateMeaningOptions(word, optionPool);
                break;

            case MEANING_TO_WORD:
                questionText = "'" + meaning + "' anlamına gelen Tatarca kelime hangisidir?";
                correctAnswer = word.getWord();
                options = generateWordOptions(word, optionPool);
                break;

            case MULTIPLE_CHOICE:
            default:
                questionText = "'" + word.getWord() + "' kelimesinin İngilizce karşılığı nedir?";
                correctAnswer = meaning;
                options = generateMeaningOptions(word, optionPool);
                break;
        }

        return Quiz.Question.builder()
                .id(UUID.randomUUID().toString())
                .questionText(questionText)
                .wordId(word.getId())
                .word(word.getWord())
                .options(options)
                .correctAnswer(correctAnswer)
                .build();
    }

    /**
     * Anlam seçenekleri oluştur
     */
    private List<Quiz.Option> generateMeaningOptions(WordEntry correctWord, List<WordEntry> optionPool) {
        List<Quiz.Option> options = new ArrayList<>();

        // Doğru cevabı ekle
        String correctMeaning = correctWord.getSensesCount() > 0 && correctWord.getSenses(0).getGlossesCount() > 0
                ? correctWord.getSenses(0).getGlosses(0)
                : "Unknown";

        options.add(Quiz.Option.builder()
                .id(UUID.randomUUID().toString())
                .text(correctMeaning)
                .build());

        // Yanlış seçenekler ekle
        List<WordEntry> wrongOptions = optionPool.stream()
                .filter(w -> !w.getId().equals(correctWord.getId()))
                .filter(w -> w.getSensesCount() > 0 && w.getSenses(0).getGlossesCount() > 0)
                .limit(3)
                .collect(Collectors.toList());

        for (WordEntry wrongWord : wrongOptions) {
            options.add(Quiz.Option.builder()
                    .id(UUID.randomUUID().toString())
                    .text(wrongWord.getSenses(0).getGlosses(0))
                    .build());
        }

        // Seçenekleri karıştır
        Collections.shuffle(options, random);
        return options;
    }

    /**
     * Kelime seçenekleri oluştur
     */
    private List<Quiz.Option> generateWordOptions(WordEntry correctWord, List<WordEntry> optionPool) {
        List<Quiz.Option> options = new ArrayList<>();

        // Doğru cevabı ekle
        options.add(Quiz.Option.builder()
                .id(UUID.randomUUID().toString())
                .text(correctWord.getWord())
                .build());

        // Yanlış seçenekler ekle
        List<WordEntry> wrongOptions = optionPool.stream()
                .filter(w -> !w.getId().equals(correctWord.getId()))
                .limit(3)
                .collect(Collectors.toList());

        for (WordEntry wrongWord : wrongOptions) {
            options.add(Quiz.Option.builder()
                    .id(UUID.randomUUID().toString())
                    .text(wrongWord.getWord())
                    .build());
        }

        // Seçenekleri karıştır
        Collections.shuffle(options, random);
        return options;
    }

    /**
     * Cevabı kontrol et ve kaydet
     */
    public AnswerResult submitAnswer(String quizId, String questionId, String userId, String selectedAnswer) {
        log.info("Cevap kontrol ediliyor: quizId={}, questionId={}", quizId, questionId);

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz bulunamadı: " + quizId));

        Quiz.Question question = quiz.getQuestions().stream()
                .filter(q -> q.getId().equals(questionId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Soru bulunamadı: " + questionId));

        boolean isCorrect = question.getCorrectAnswer().equalsIgnoreCase(selectedAnswer);
        question.setUserAnswer(selectedAnswer);
        question.setCorrect(isCorrect);

        // İlerlemeyi kaydet
        userProgressService.recordAnswer(userId, question.getWordId(), question.getWord(), isCorrect, 0);

        // Quiz'i güncelle
        quizRepository.save(quiz);

        int pointsEarned = isCorrect ? 10 : 0;

        return new AnswerResult(
                isCorrect,
                question.getCorrectAnswer(),
                isCorrect ? "Doğru!" : "Yanlış. Doğru cevap: " + question.getCorrectAnswer(),
                pointsEarned
        );
    }

    /**
     * Quiz'i tamamla
     */
    public Quiz completeQuiz(String quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz bulunamadı: " + quizId));

        int correctCount = (int) quiz.getQuestions().stream()
                .filter(Quiz.Question::isCorrect)
                .count();

        quiz.setCorrectAnswers(correctCount);
        quiz.setScore((correctCount * 100) / quiz.getTotalQuestions());
        quiz.setStatus(Quiz.QuizStatus.COMPLETED);
        quiz.setCompletedAt(LocalDateTime.now());

        return quizRepository.save(quiz);
    }

    /**
     * Quiz'i getir
     */
    public Optional<Quiz> getQuiz(String quizId) {
        return quizRepository.findById(quizId);
    }

    /**
     * Kullanıcının quiz'lerini getir
     */
    public List<Quiz> getUserQuizzes(String userId) {
        return quizRepository.findByUserId(userId);
    }

    /**
     * Cevap Sonucu
     */
    public record AnswerResult(
            boolean isCorrect,
            String correctAnswer,
            String explanation,
            int pointsEarned
    ) {}
}







