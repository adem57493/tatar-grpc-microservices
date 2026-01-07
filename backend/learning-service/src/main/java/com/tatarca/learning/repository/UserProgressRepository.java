package com.tatarca.learning.repository;

import com.tatarca.learning.model.UserProgress;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Kullanıcı İlerleme Repository
 */
@Repository
public interface UserProgressRepository extends MongoRepository<UserProgress, String> {

    Optional<UserProgress> findByUserId(String userId);

    @Query("{ 'userId': ?0, 'learnedWords.wordId': ?1 }")
    Optional<UserProgress> findByUserIdAndWordId(String userId, String wordId);

    List<UserProgress> findByLastActivityDateAfter(LocalDateTime date);

    @Query("{ 'stats.totalWordsMastered': { $gte: ?0 } }")
    List<UserProgress> findTopLearners(int minMasteredWords);

    @Query(value = "{ 'streakDays': { $gt: 0 } }", sort = "{ 'streakDays': -1 }")
    List<UserProgress> findTopStreaks();
}







