package com.tatarca.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import reactor.core.publisher.Mono;

/**
 * Gateway Yapılandırması
 * Global filtreler ve performans ölçümü
 */
@Slf4j
@Configuration
public class GatewayConfig {

    /**
     * İstek Zamanı Ölçüm Filtresi
     * Her isteğin işlenme süresini ölçer ve loglar
     */
    @Bean
    @Order(-1)
    public GlobalFilter requestTimingFilter() {
        return (exchange, chain) -> {
            long startTime = System.currentTimeMillis();
            String requestPath = exchange.getRequest().getPath().value();
            String method = exchange.getRequest().getMethod().name();

            log.info("Gateway İstek Başladı: {} {}", method, requestPath);

            return chain.filter(exchange).then(Mono.fromRunnable(() -> {
                long duration = System.currentTimeMillis() - startTime;
                int statusCode = exchange.getResponse().getStatusCode() != null 
                        ? exchange.getResponse().getStatusCode().value() 
                        : 0;

                log.info("Gateway İstek Tamamlandı: {} {} - Durum: {} - Süre: {}ms",
                        method, requestPath, statusCode, duration);

                // Performans metrikleri için header ekle
                exchange.getResponse().getHeaders().add("X-Response-Time-Ms", String.valueOf(duration));
            }));
        };
    }

    /**
     * İstek Loglama Filtresi
     */
    @Bean
    @Order(0)
    public GlobalFilter loggingFilter() {
        return (exchange, chain) -> {
            String requestId = java.util.UUID.randomUUID().toString().substring(0, 8);
            
            exchange.getRequest().mutate()
                    .header("X-Request-ID", requestId)
                    .build();

            log.debug("İstek ID: {} - Headers: {}", 
                    requestId, 
                    exchange.getRequest().getHeaders().toSingleValueMap());

            return chain.filter(exchange);
        };
    }
}







