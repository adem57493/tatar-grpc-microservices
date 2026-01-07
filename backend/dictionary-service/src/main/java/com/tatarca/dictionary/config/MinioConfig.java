package com.tatarca.dictionary.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO Object Storage Yapılandırması
 * JSON dosyaları ve diğer veriler MinIO üzerinde saklanır
 */
@Slf4j
@Configuration
public class MinioConfig {

    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.access-key}")
    private String accessKey;

    @Value("${minio.secret-key}")
    private String secretKey;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Bean
    public MinioClient minioClient() {
        log.info("MinIO Client oluşturuluyor - endpoint={}", endpoint);
        
        MinioClient minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();

        // Bucket'ı kontrol et ve yoksa oluştur
        try {
            boolean bucketExists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build()
            );
            
            if (!bucketExists) {
                log.info("Bucket oluşturuluyor: {}", bucketName);
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(bucketName).build()
                );
                log.info("Bucket başarıyla oluşturuldu: {}", bucketName);
            } else {
                log.info("Bucket zaten mevcut: {}", bucketName);
            }
        } catch (Exception e) {
            log.warn("MinIO bucket kontrolü başarısız (MinIO çalışmıyor olabilir): {}", e.getMessage());
        }

        return minioClient;
    }
}







