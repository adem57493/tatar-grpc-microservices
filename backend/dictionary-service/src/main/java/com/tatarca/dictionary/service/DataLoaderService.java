package com.tatarca.dictionary.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tatarca.dictionary.model.DictionaryEntry;
import com.tatarca.dictionary.repository.DictionaryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Veri Yükleme Servisi
 * JSONL dosyasından Tatarca-İngilizce sözlük verilerini MongoDB'ye yükler
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataLoaderService {

    private final DictionaryRepository dictionaryRepository;
    private final MinioStorageService minioStorageService;
    private final ObjectMapper objectMapper;

    /**
     * Yerel JSONL dosyasından veri yükle
     */
    public int loadFromLocalFile(String filePath) {
        log.info("Yerel dosyadan veri yükleniyor: {}", filePath);
        
        long startTime = System.currentTimeMillis();
        int totalLoaded = 0;
        List<DictionaryEntry> batch = new ArrayList<>();
        int batchSize = 100;

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    DictionaryEntry entry = parseJsonLine(line);
                    if (entry != null) {
                        batch.add(entry);
                        
                        if (batch.size() >= batchSize) {
                            dictionaryRepository.saveAll(batch);
                            totalLoaded += batch.size();
                            log.info("{} kayıt yüklendi...", totalLoaded);
                            batch.clear();
                        }
                    }
                } catch (Exception e) {
                    log.warn("Satır {} işlenemedi: {}", lineNumber, e.getMessage());
                }
            }

            // Kalan kayıtları yükle
            if (!batch.isEmpty()) {
                dictionaryRepository.saveAll(batch);
                totalLoaded += batch.size();
            }

        } catch (Exception e) {
            log.error("Dosya okuma hatası: {}", e.getMessage());
            throw new RuntimeException("Veri yüklenemedi", e);
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("Veri yükleme tamamlandı: {} kayıt, {} ms", totalLoaded, duration);
        
        return totalLoaded;
    }

    /**
     * MinIO'dan JSONL dosyasını yükle
     */
    public int loadFromMinio(String objectName) {
        log.info("MinIO'dan veri yükleniyor: {}", objectName);
        
        long startTime = System.currentTimeMillis();
        int totalLoaded = 0;
        List<DictionaryEntry> batch = new ArrayList<>();
        int batchSize = 100;

        try (InputStream inputStream = minioStorageService.downloadFile(objectName);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    DictionaryEntry entry = parseJsonLine(line);
                    if (entry != null) {
                        batch.add(entry);
                        
                        if (batch.size() >= batchSize) {
                            dictionaryRepository.saveAll(batch);
                            totalLoaded += batch.size();
                            log.info("{} kayıt yüklendi...", totalLoaded);
                            batch.clear();
                        }
                    }
                } catch (Exception e) {
                    log.warn("Satır {} işlenemedi: {}", lineNumber, e.getMessage());
                }
            }

            // Kalan kayıtları yükle
            if (!batch.isEmpty()) {
                dictionaryRepository.saveAll(batch);
                totalLoaded += batch.size();
            }

        } catch (Exception e) {
            log.error("MinIO okuma hatası: {}", e.getMessage());
            throw new RuntimeException("MinIO'dan veri yüklenemedi", e);
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("MinIO'dan veri yükleme tamamlandı: {} kayıt, {} ms", totalLoaded, duration);
        
        return totalLoaded;
    }

    /**
     * JSON satırını DictionaryEntry'ye dönüştür
     */
    private DictionaryEntry parseJsonLine(String line) throws Exception {
        JsonNode rootNode = objectMapper.readTree(line);
        
        DictionaryEntry entry = DictionaryEntry.builder()
                .id(UUID.randomUUID().toString())
                .word(getTextValue(rootNode, "word"))
                .pos(getTextValue(rootNode, "pos"))
                .lang(getTextValue(rootNode, "lang"))
                .langCode(getTextValue(rootNode, "lang_code"))
                .etymologyText(getTextValue(rootNode, "etymology_text"))
                .build();

        // Senses (Anlamlar)
        if (rootNode.has("senses") && rootNode.get("senses").isArray()) {
            List<DictionaryEntry.Sense> senses = new ArrayList<>();
            for (JsonNode senseNode : rootNode.get("senses")) {
                DictionaryEntry.Sense sense = DictionaryEntry.Sense.builder()
                        .id(getTextValue(senseNode, "id"))
                        .glosses(getStringList(senseNode, "glosses"))
                        .tags(getStringList(senseNode, "tags"))
                        .build();

                // Examples
                if (senseNode.has("examples") && senseNode.get("examples").isArray()) {
                    List<DictionaryEntry.Example> examples = new ArrayList<>();
                    for (JsonNode exampleNode : senseNode.get("examples")) {
                        examples.add(DictionaryEntry.Example.builder()
                                .text(getTextValue(exampleNode, "text"))
                                .english(getTextValue(exampleNode, "english"))
                                .translation(getTextValue(exampleNode, "translation"))
                                .ref(getTextValue(exampleNode, "ref"))
                                .type(getTextValue(exampleNode, "type"))
                                .build());
                    }
                    sense.setExamples(examples);
                }

                senses.add(sense);
            }
            entry.setSenses(senses);
        }

        // Forms (Kelime formları)
        if (rootNode.has("forms") && rootNode.get("forms").isArray()) {
            List<DictionaryEntry.WordForm> forms = new ArrayList<>();
            for (JsonNode formNode : rootNode.get("forms")) {
                forms.add(DictionaryEntry.WordForm.builder()
                        .form(getTextValue(formNode, "form"))
                        .tags(getStringList(formNode, "tags"))
                        .source(getTextValue(formNode, "source"))
                        .roman(getTextValue(formNode, "roman"))
                        .build());
            }
            entry.setForms(forms);
        }

        return entry;
    }

    /**
     * JSON node'dan text değer al
     */
    private String getTextValue(JsonNode node, String fieldName) {
        if (node.has(fieldName) && !node.get(fieldName).isNull()) {
            return node.get(fieldName).asText();
        }
        return null;
    }

    /**
     * JSON node'dan string listesi al
     */
    private List<String> getStringList(JsonNode node, String fieldName) {
        if (node.has(fieldName) && node.get(fieldName).isArray()) {
            List<String> list = new ArrayList<>();
            for (JsonNode item : node.get(fieldName)) {
                list.add(item.asText());
            }
            return list;
        }
        return null;
    }

    /**
     * Veritabanını temizle
     */
    public void clearDatabase() {
        log.info("Veritabanı temizleniyor...");
        dictionaryRepository.deleteAll();
        log.info("Veritabanı temizlendi");
    }

    /**
     * Veri istatistiklerini getir
     */
    public DataStatistics getStatistics() {
        long totalWords = dictionaryRepository.count();
        long nouns = dictionaryRepository.countByPos("noun");
        long verbs = dictionaryRepository.countByPos("verb");
        long adjectives = dictionaryRepository.countByPos("adj");
        long properNouns = dictionaryRepository.countByPos("name");
        long numerals = dictionaryRepository.countByPos("num");
        
        return new DataStatistics(totalWords, nouns, verbs, adjectives, properNouns, numerals);
    }

    /**
     * Veri İstatistikleri
     */
    public record DataStatistics(
            long totalWords,
            long nouns,
            long verbs,
            long adjectives,
            long properNouns,
            long numerals
    ) {}
}







