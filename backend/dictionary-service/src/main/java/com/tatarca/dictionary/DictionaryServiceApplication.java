package com.tatarca.dictionary;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Tatarca Sözlük Mikroservisi
 * Bu servis, Tatarca-İngilizce kelime sözlüğünü yönetir.
 * gRPC protokolü üzerinden diğer mikroservislerle iletişim kurar.
 */
@SpringBootApplication
public class DictionaryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DictionaryServiceApplication.class, args);
    }
}







