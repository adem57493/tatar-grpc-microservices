package com.tatarca.dictionary.controller;

import com.tatarca.dictionary.model.DictionaryEntry;
import com.tatarca.dictionary.service.DataLoaderService;
import com.tatarca.dictionary.service.DictionaryBusinessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API Controller
 * gRPC ile karşılaştırma için REST endpoint'leri sağlar
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/dictionary")
@RequiredArgsConstructor
public class DictionaryRestController {

    private final DictionaryBusinessService dictionaryBusinessService;
    private final DataLoaderService dataLoaderService;

    /**
     * Kelime ara
     */
    @GetMapping("/search")
    public ResponseEntity<Page<DictionaryEntry>> searchWords(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("REST: Kelime aranıyor - query={}, page={}, size={}", query, page, size);
        long startTime = System.currentTimeMillis();
        
        Page<DictionaryEntry> results = dictionaryBusinessService.searchWords(query, page, size);
        
        long duration = System.currentTimeMillis() - startTime;
        log.info("REST: Arama tamamlandı - süre={}ms, sonuç={}", duration, results.getTotalElements());
        
        return ResponseEntity.ok(results);
    }

    /**
     * Tüm kelimeleri listele
     */
    @GetMapping
    public ResponseEntity<Page<DictionaryEntry>> getAllWords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("REST: Tüm kelimeler getiriliyor - page={}, size={}", page, size);
        return ResponseEntity.ok(dictionaryBusinessService.getAllWords(page, size));
    }

    /**
     * ID'ye göre kelime getir
     */
    @GetMapping("/{id}")
    public ResponseEntity<DictionaryEntry> getWordById(@PathVariable String id) {
        log.info("REST: Kelime getiriliyor - id={}", id);
        return dictionaryBusinessService.getWordById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Kelimeye göre arama
     */
    @GetMapping("/word/{word}")
    public ResponseEntity<DictionaryEntry> getWordByName(@PathVariable String word) {
        log.info("REST: Kelime aranıyor - word={}", word);
        return dictionaryBusinessService.getWordByName(word)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Kelime türüne göre filtreleme
     */
    @GetMapping("/type/{pos}")
    public ResponseEntity<Page<DictionaryEntry>> getWordsByType(
            @PathVariable String pos,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("REST: Kelime türüne göre filtreleme - pos={}", pos);
        return ResponseEntity.ok(dictionaryBusinessService.getWordsByType(pos, page, size));
    }

    /**
     * Rastgele kelimeler getir
     */
    @GetMapping("/random")
    public ResponseEntity<List<DictionaryEntry>> getRandomWords(
            @RequestParam(defaultValue = "5") int count
    ) {
        log.info("REST: Rastgele {} kelime getiriliyor", count);
        return ResponseEntity.ok(dictionaryBusinessService.getRandomWords(count));
    }

    /**
     * İngilizce anlama göre arama
     */
    @GetMapping("/gloss")
    public ResponseEntity<Page<DictionaryEntry>> searchByGloss(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("REST: İngilizce anlama göre arama - query={}", query);
        return ResponseEntity.ok(dictionaryBusinessService.searchByGloss(query, page, size));
    }

    /**
     * Etimolojisi olan kelimeleri getir
     */
    @GetMapping("/with-etymology")
    public ResponseEntity<Page<DictionaryEntry>> getWordsWithEtymology(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(dictionaryBusinessService.getWordsWithEtymology(page, size));
    }

    /**
     * Örnek cümlesi olan kelimeleri getir
     */
    @GetMapping("/with-examples")
    public ResponseEntity<Page<DictionaryEntry>> getWordsWithExamples(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(dictionaryBusinessService.getWordsWithExamples(page, size));
    }

    /**
     * Veri istatistikleri
     */
    @GetMapping("/stats")
    public ResponseEntity<DataLoaderService.DataStatistics> getStatistics() {
        return ResponseEntity.ok(dataLoaderService.getStatistics());
    }

    /**
     * Yerel dosyadan veri yükle
     */
    @PostMapping("/load")
    public ResponseEntity<Map<String, Object>> loadData(@RequestParam String filePath) {
        log.info("REST: Veri yükleme başlatılıyor - filePath={}", filePath);
        long startTime = System.currentTimeMillis();
        
        int count = dataLoaderService.loadFromLocalFile(filePath);
        
        long duration = System.currentTimeMillis() - startTime;
        
        return ResponseEntity.ok(Map.of(
                "success", true,
                "loadedCount", count,
                "durationMs", duration
        ));
    }

    /**
     * Veritabanını temizle
     */
    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearDatabase() {
        log.info("REST: Veritabanı temizleniyor");
        dataLoaderService.clearDatabase();
        return ResponseEntity.ok(Map.of("success", true, "message", "Veritabanı temizlendi"));
    }
}

