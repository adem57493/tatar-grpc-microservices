package com.tatarca.dictionary.service;

import com.tatarca.dictionary.model.DictionaryEntry;
import com.tatarca.dictionary.repository.DictionaryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Sözlük İş Mantığı Servisi
 * Kelime arama, filtreleme ve yönetim işlemlerini gerçekleştirir
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictionaryBusinessService {

    private final DictionaryRepository dictionaryRepository;
    private final Random random = new Random();

    /**
     * Kelime ara (kelime veya anlam içinde)
     */
    public Page<DictionaryEntry> searchWords(String query, int page, int size) {
        log.info("Kelime aranıyor: query={}, page={}, size={}", query, page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by("word").ascending());
        return dictionaryRepository.searchByWordOrGloss(query, pageable);
    }

    /**
     * Tüm kelimeleri listele
     */
    public Page<DictionaryEntry> getAllWords(int page, int size) {
        log.info("Tüm kelimeler getiriliyor: page={}, size={}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by("word").ascending());
        return dictionaryRepository.findAll(pageable);
    }

    /**
     * ID'ye göre kelime getir
     */
    public Optional<DictionaryEntry> getWordById(String id) {
        log.info("Kelime getiriliyor: id={}", id);
        return dictionaryRepository.findById(id);
    }

    /**
     * Kelimeye göre arama
     */
    public Optional<DictionaryEntry> getWordByName(String word) {
        log.info("Kelime aranıyor: word={}", word);
        return dictionaryRepository.findByWordIgnoreCase(word);
    }

    /**
     * Kelime türüne göre filtreleme
     */
    public Page<DictionaryEntry> getWordsByType(String pos, int page, int size) {
        log.info("Kelime türüne göre filtreleme: pos={}, page={}, size={}", pos, page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by("word").ascending());
        return dictionaryRepository.findByPos(pos, pageable);
    }

    /**
     * Rastgele kelimeler getir
     */
    public List<DictionaryEntry> getRandomWords(int count) {
        log.info("Rastgele {} kelime getiriliyor", count);
        
        long totalCount = dictionaryRepository.count();
        if (totalCount == 0) {
            return Collections.emptyList();
        }

        // Rastgele offsetler oluştur
        List<DictionaryEntry> allWords = dictionaryRepository.findAll();
        if (allWords.size() <= count) {
            return allWords;
        }

        // Shuffle ve ilk count kadar al
        Collections.shuffle(allWords, random);
        return allWords.stream().limit(count).collect(Collectors.toList());
    }

    /**
     * Kelime ile başlayan kelimeleri getir
     */
    public Page<DictionaryEntry> getWordsStartingWith(String prefix, int page, int size) {
        log.info("Kelime başlangıcına göre arama: prefix={}", prefix);
        Pageable pageable = PageRequest.of(page, size, Sort.by("word").ascending());
        return dictionaryRepository.findByWordStartingWith(prefix, pageable);
    }

    /**
     * İngilizce anlama göre arama
     */
    public Page<DictionaryEntry> searchByGloss(String gloss, int page, int size) {
        log.info("İngilizce anlama göre arama: gloss={}", gloss);
        Pageable pageable = PageRequest.of(page, size, Sort.by("word").ascending());
        return dictionaryRepository.findByGlossContaining(gloss, pageable);
    }

    /**
     * Toplam kelime sayısı
     */
    public long getTotalWordCount() {
        return dictionaryRepository.count();
    }

    /**
     * Kelime türüne göre sayı
     */
    public long getWordCountByType(String pos) {
        return dictionaryRepository.countByPos(pos);
    }

    /**
     * Yeni kelime kaydet
     */
    public DictionaryEntry saveWord(DictionaryEntry entry) {
        log.info("Kelime kaydediliyor: word={}", entry.getWord());
        return dictionaryRepository.save(entry);
    }

    /**
     * Birden fazla kelime kaydet
     */
    public List<DictionaryEntry> saveAllWords(List<DictionaryEntry> entries) {
        log.info("{} kelime kaydediliyor", entries.size());
        return dictionaryRepository.saveAll(entries);
    }

    /**
     * Kelime sil
     */
    public void deleteWord(String id) {
        log.info("Kelime siliniyor: id={}", id);
        dictionaryRepository.deleteById(id);
    }

    /**
     * Etimolojisi olan kelimeleri getir
     */
    public Page<DictionaryEntry> getWordsWithEtymology(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("word").ascending());
        return dictionaryRepository.findWordsWithEtymology(pageable);
    }

    /**
     * Örnek cümlesi olan kelimeleri getir
     */
    public Page<DictionaryEntry> getWordsWithExamples(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("word").ascending());
        return dictionaryRepository.findWordsWithExamples(pageable);
    }
}







