package com.tatarca.learning.repository;

import com.tatarca.learning.model.Quiz;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Quiz Repository
 */
@Repository
public interface QuizRepository extends MongoRepository<Quiz, String> {

    List<Quiz> findByUserId(String userId);

    Page<Quiz> findByUserId(String userId, Pageable pageable);

    List<Quiz> findByUserIdAndStatus(String userId, Quiz.QuizStatus status);

    List<Quiz> findByUserIdAndCreatedAtAfter(String userId, LocalDateTime date);

    long countByUserIdAndStatus(String userId, Quiz.QuizStatus status);

    long countByUserIdAndCreatedAtAfter(String userId, LocalDateTime date);
}







