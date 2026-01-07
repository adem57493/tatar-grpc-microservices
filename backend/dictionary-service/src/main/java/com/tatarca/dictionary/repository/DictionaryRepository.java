package com.tatarca.dictionary.repository;

import com.tatarca.dictionary.model.DictionaryEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Sözlük Repository
 * MongoDB üzerinde kelime sorgulamaları yapar
 */
@Repository
public interface DictionaryRepository extends MongoRepository<DictionaryEntry, String> {

    /**
     * Kelimeye göre arama (tam eşleşme)
     */
    Optional<DictionaryEntry> findByWord(String word);

    /**
     * Kelimeye göre arama (büyük/küçük harf duyarsız)
     */
    Optional<DictionaryEntry> findByWordIgnoreCase(String word);

    /**
     * Kelime içinde arama (regex ile)
     */
    @Query("{ 'word': { $regex: ?0, $options: 'i' } }")
    Page<DictionaryEntry> findByWordContaining(String word, Pageable pageable);

    /**
     * Kelime başlangıcına göre arama
     */
    @Query("{ 'word': { $regex: '^?0', $options: 'i' } }")
    Page<DictionaryEntry> findByWordStartingWith(String prefix, Pageable pageable);

    /**
     * Kelime türüne göre filtreleme
     */
    Page<DictionaryEntry> findByPos(String pos, Pageable pageable);

    /**
     * Kelime türüne göre sayma
     */
    long countByPos(String pos);

    /**
     * İngilizce anlama göre arama
     */
    @Query("{ 'senses.glosses': { $regex: ?0, $options: 'i' } }")
    Page<DictionaryEntry> findByGlossContaining(String gloss, Pageable pageable);

    /**
     * Full-text arama (kelime ve anlamda)
     */
    @Query("{ $or: [ " +
           "{ 'word': { $regex: ?0, $options: 'i' } }, " +
           "{ 'senses.glosses': { $regex: ?0, $options: 'i' } } " +
           "] }")
    Page<DictionaryEntry> searchByWordOrGloss(String query, Pageable pageable);

    /**
     * Rastgele kelimeler getir
     */
    @Query(value = "{}", sort = "{ $natural: 1 }")
    List<DictionaryEntry> findRandomWords(Pageable pageable);

    /**
     * Tüm kelime türlerini getir
     */
    @Query(value = "{}", fields = "{ 'pos': 1 }")
    List<DictionaryEntry> findAllPos();

    /**
     * Etimolojisi olan kelimeleri getir
     */
    @Query("{ 'etymologyText': { $exists: true, $ne: null } }")
    Page<DictionaryEntry> findWordsWithEtymology(Pageable pageable);

    /**
     * Örnek cümlesi olan kelimeleri getir
     */
    @Query("{ 'senses.examples': { $exists: true, $not: { $size: 0 } } }")
    Page<DictionaryEntry> findWordsWithExamples(Pageable pageable);
}







