package com.tatarca.learning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Tatarca Öğrenme Mikroservisi
 * Quiz oluşturma, ilerleme takibi ve spaced repetition sistemi sağlar.
 * Dictionary Service ile gRPC üzerinden iletişim kurar.
 */
@SpringBootApplication
public class LearningServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LearningServiceApplication.class, args);
    }
}







