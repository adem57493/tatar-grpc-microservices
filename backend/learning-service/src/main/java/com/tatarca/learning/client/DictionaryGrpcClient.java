package com.tatarca.learning.client;

import com.tatarca.grpc.dictionary.*;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * Dictionary Service gRPC Client
 * Dictionary mikroservisine gRPC üzerinden bağlanır
 */
@Slf4j
@Service
public class DictionaryGrpcClient {

    @GrpcClient("dictionary-service")
    private DictionaryServiceGrpc.DictionaryServiceBlockingStub dictionaryStub;

    /**
     * Rastgele kelimeler getir
     */
    public List<WordEntry> getRandomWords(int count) {
        try {
            log.info("gRPC Client: {} rastgele kelime isteniyor", count);
            long startTime = System.currentTimeMillis();

            GetRandomWordsRequest request = GetRandomWordsRequest.newBuilder()
                    .setCount(count)
                    .build();

            GetRandomWordsResponse response = dictionaryStub.getRandomWords(request);

            long duration = System.currentTimeMillis() - startTime;
            log.info("gRPC Client: {} kelime alındı - süre={}ms", response.getWordsCount(), duration);

            return response.getWordsList();
        } catch (StatusRuntimeException e) {
            log.error("gRPC Client hatası: {}", e.getStatus());
            return Collections.emptyList();
        }
    }

    /**
     * ID'ye göre kelime getir
     */
    public WordEntry getWordById(String id) {
        try {
            log.info("gRPC Client: Kelime isteniyor - id={}", id);

            GetWordByIdRequest request = GetWordByIdRequest.newBuilder()
                    .setId(id)
                    .build();

            return dictionaryStub.getWordById(request);
        } catch (StatusRuntimeException e) {
            log.error("gRPC Client hatası: {}", e.getStatus());
            return null;
        }
    }

    /**
     * Kelime ara
     */
    public List<WordEntry> searchWords(String query, int page, int size) {
        try {
            log.info("gRPC Client: Kelime aranıyor - query={}", query);
            long startTime = System.currentTimeMillis();

            SearchWordRequest request = SearchWordRequest.newBuilder()
                    .setQuery(query)
                    .setPage(page)
                    .setSize(size)
                    .build();

            SearchWordResponse response = dictionaryStub.searchWord(request);

            long duration = System.currentTimeMillis() - startTime;
            log.info("gRPC Client: {} kelime bulundu - süre={}ms", response.getTotalCount(), duration);

            return response.getWordsList();
        } catch (StatusRuntimeException e) {
            log.error("gRPC Client hatası: {}", e.getStatus());
            return Collections.emptyList();
        }
    }

    /**
     * Kelime türüne göre getir
     */
    public List<WordEntry> getWordsByType(String pos, int page, int size) {
        try {
            log.info("gRPC Client: Kelime türüne göre getiriliyor - pos={}", pos);

            GetWordsByTypeRequest request = GetWordsByTypeRequest.newBuilder()
                    .setPos(pos)
                    .setPage(page)
                    .setSize(size)
                    .build();

            GetAllWordsResponse response = dictionaryStub.getWordsByType(request);

            return response.getWordsList();
        } catch (StatusRuntimeException e) {
            log.error("gRPC Client hatası: {}", e.getStatus());
            return Collections.emptyList();
        }
    }
}







