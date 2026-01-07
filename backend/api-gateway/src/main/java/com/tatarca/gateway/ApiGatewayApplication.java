package com.tatarca.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Tatarca Dil Öğrenme Uygulaması - API Gateway
 * 
 * Tüm frontend isteklerini yöneten merkezi gateway.
 * REST ve gRPC performans karşılaştırması için test endpoint'leri içerir.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}







