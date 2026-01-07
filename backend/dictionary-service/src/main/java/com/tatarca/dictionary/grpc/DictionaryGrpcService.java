package com.tatarca.dictionary.grpc;

import com.tatarca.dictionary.model.DictionaryEntry;
import com.tatarca.dictionary.service.DictionaryBusinessService;
import com.tatarca.grpc.dictionary.*;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.stream.Collectors;

/**
 * gRPC Sözlük Servisi Implementasyonu
 * Mikroservisler arası yüksek performanslı iletişim sağlar
 */
@Slf4j
@GrpcService
@RequiredArgsConstructor
public class DictionaryGrpcService extends DictionaryServiceGrpc.DictionaryServiceImplBase {

    private final DictionaryBusinessService dictionaryBusinessService;

    /**
     * Kelime arama
     */
    @Override
    public void searchWord(SearchWordRequest request, StreamObserver<SearchWordResponse> responseObserver) {
        log.info("gRPC: Kelime aranıyor - query={}", request.getQuery());
        
        long startTime = System.currentTimeMillis();
        
        Page<DictionaryEntry> results = dictionaryBusinessService.searchWords(
                request.getQuery(),
                request.getPage(),
                request.getSize() > 0 ? request.getSize() : 10
        );

        SearchWordResponse response = SearchWordResponse.newBuilder()
                .addAllWords(results.getContent().stream()
                        .map(this::convertToProto)
                        .collect(Collectors.toList()))
                .setTotalCount(results.getTotalElements())
                .setPage(request.getPage())
                .setSize(request.getSize())
                .build();

        long duration = System.currentTimeMillis() - startTime;
        log.info("gRPC: Arama tamamlandı - süre={}ms, sonuç={}", duration, results.getTotalElements());

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * Tüm kelimeleri listele
     */
    @Override
    public void getAllWords(GetAllWordsRequest request, StreamObserver<GetAllWordsResponse> responseObserver) {
        log.info("gRPC: Tüm kelimeler getiriliyor - page={}, size={}", request.getPage(), request.getSize());

        long startTime = System.currentTimeMillis();

        Page<DictionaryEntry> results = dictionaryBusinessService.getAllWords(
                request.getPage(),
                request.getSize() > 0 ? request.getSize() : 10
        );

        GetAllWordsResponse response = GetAllWordsResponse.newBuilder()
                .addAllWords(results.getContent().stream()
                        .map(this::convertToProto)
                        .collect(Collectors.toList()))
                .setTotalCount(results.getTotalElements())
                .setPage(request.getPage())
                .setSize(request.getSize())
                .build();

        long duration = System.currentTimeMillis() - startTime;
        log.info("gRPC: Listeleme tamamlandı - süre={}ms", duration);

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * ID'ye göre kelime getir
     */
    @Override
    public void getWordById(GetWordByIdRequest request, StreamObserver<WordEntry> responseObserver) {
        log.info("gRPC: Kelime getiriliyor - id={}", request.getId());

        dictionaryBusinessService.getWordById(request.getId())
                .ifPresentOrElse(
                        entry -> {
                            responseObserver.onNext(convertToProto(entry));
                            responseObserver.onCompleted();
                        },
                        () -> {
                            responseObserver.onError(
                                    io.grpc.Status.NOT_FOUND
                                            .withDescription("Kelime bulunamadı: " + request.getId())
                                            .asRuntimeException()
                            );
                        }
                );
    }

    /**
     * Rastgele kelimeler getir
     */
    @Override
    public void getRandomWords(GetRandomWordsRequest request, StreamObserver<GetRandomWordsResponse> responseObserver) {
        log.info("gRPC: Rastgele {} kelime getiriliyor", request.getCount());

        long startTime = System.currentTimeMillis();

        List<DictionaryEntry> randomWords = dictionaryBusinessService.getRandomWords(
                request.getCount() > 0 ? request.getCount() : 5
        );

        GetRandomWordsResponse response = GetRandomWordsResponse.newBuilder()
                .addAllWords(randomWords.stream()
                        .map(this::convertToProto)
                        .collect(Collectors.toList()))
                .build();

        long duration = System.currentTimeMillis() - startTime;
        log.info("gRPC: Rastgele kelimeler getirildi - süre={}ms", duration);

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * Kelime türüne göre filtreleme
     */
    @Override
    public void getWordsByType(GetWordsByTypeRequest request, StreamObserver<GetAllWordsResponse> responseObserver) {
        log.info("gRPC: Kelime türüne göre filtreleme - pos={}", request.getPos());

        Page<DictionaryEntry> results = dictionaryBusinessService.getWordsByType(
                request.getPos(),
                request.getPage(),
                request.getSize() > 0 ? request.getSize() : 10
        );

        GetAllWordsResponse response = GetAllWordsResponse.newBuilder()
                .addAllWords(results.getContent().stream()
                        .map(this::convertToProto)
                        .collect(Collectors.toList()))
                .setTotalCount(results.getTotalElements())
                .setPage(request.getPage())
                .setSize(request.getSize())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * DictionaryEntry -> Proto WordEntry dönüşümü
     */
    private WordEntry convertToProto(DictionaryEntry entry) {
        WordEntry.Builder builder = WordEntry.newBuilder()
                .setId(entry.getId() != null ? entry.getId() : "")
                .setWord(entry.getWord() != null ? entry.getWord() : "")
                .setPos(entry.getPos() != null ? entry.getPos() : "")
                .setLang(entry.getLang() != null ? entry.getLang() : "")
                .setLangCode(entry.getLangCode() != null ? entry.getLangCode() : "");

        // Etimoloji
        if (entry.getEtymologyText() != null) {
            builder.setEtymologyText(entry.getEtymologyText());
        }

        // Senses (Anlamlar)
        if (entry.getSenses() != null) {
            entry.getSenses().forEach(sense -> {
                Sense.Builder senseBuilder = Sense.newBuilder();
                
                if (sense.getId() != null) {
                    senseBuilder.setId(sense.getId());
                }
                
                if (sense.getGlosses() != null) {
                    senseBuilder.addAllGlosses(sense.getGlosses());
                }
                
                if (sense.getTags() != null) {
                    senseBuilder.addAllTags(sense.getTags());
                }

                // Examples
                if (sense.getExamples() != null) {
                    sense.getExamples().forEach(example -> {
                        Example.Builder exampleBuilder = Example.newBuilder();
                        if (example.getText() != null) exampleBuilder.setText(example.getText());
                        if (example.getEnglish() != null) exampleBuilder.setEnglish(example.getEnglish());
                        if (example.getRef() != null) exampleBuilder.setRef(example.getRef());
                        senseBuilder.addExamples(exampleBuilder.build());
                    });
                }

                builder.addSenses(senseBuilder.build());
            });
        }

        // Forms (Kelime formları)
        if (entry.getForms() != null) {
            entry.getForms().forEach(form -> {
                WordForm.Builder formBuilder = WordForm.newBuilder()
                        .setForm(form.getForm() != null ? form.getForm() : "");
                
                if (form.getTags() != null) {
                    formBuilder.addAllTags(form.getTags());
                }
                
                if (form.getSource() != null) {
                    formBuilder.setSource(form.getSource());
                }
                
                builder.addForms(formBuilder.build());
            });
        }

        return builder.build();
    }
}







