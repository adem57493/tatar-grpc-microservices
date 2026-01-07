package com.tatarca.gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Gateway Sağlık Kontrolü ve Bilgi Endpoint'leri
 */
@RestController
@RequestMapping("/api/gateway")
public class HealthController {

    /**
     * Gateway durumu
     */
    @GetMapping("/health")
    public Mono<Map<String, Object>> health() {
        return Mono.just(Map.of(
                "status", "UP",
                "service", "API Gateway",
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    /**
     * Gateway bilgileri
     */
    @GetMapping("/info")
    public Mono<Map<String, Object>> info() {
        return Mono.just(Map.of(
                "application", "Tatarca Dil Öğrenme Uygulaması",
                "version", "1.0.0",
                "description", "API Gateway - Mikroservisler arası yönlendirme",
                "endpoints", Map.of(
                        "dictionary", "/api/v1/dictionary/**",
                        "learning", "/api/v1/learning/**"
                ),
                "testEndpoints", Map.of(
                        "restDictionary", "/test/rest/dictionary/**",
                        "restLearning", "/test/rest/learning/**"
                )
        ));
    }

    /**
     * Servis durumları
     */
    @GetMapping("/services")
    public Mono<Map<String, Object>> services() {
        return Mono.just(Map.of(
                "services", new Object[]{
                        Map.of(
                                "name", "Dictionary Service",
                                "restUrl", "http://localhost:8081",
                                "grpcPort", 9090,
                                "status", "configured"
                        ),
                        Map.of(
                                "name", "Learning Service",
                                "restUrl", "http://localhost:8082",
                                "grpcPort", 9091,
                                "status", "configured"
                        )
                }
        ));
    }
}







