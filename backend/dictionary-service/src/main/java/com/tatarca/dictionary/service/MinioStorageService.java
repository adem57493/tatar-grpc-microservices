package com.tatarca.dictionary.service;

import io.minio.*;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * MinIO Object Storage Servisi
 * JSON dosyaları ve diğer verilerin yönetimini sağlar
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MinioStorageService {

    private final MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    /**
     * Dosya yükle
     */
    public void uploadFile(String objectName, byte[] content, String contentType) {
        try {
            log.info("Dosya yükleniyor: {} (boyut: {} bytes)", objectName, content.length);
            
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(new ByteArrayInputStream(content), content.length, -1)
                            .contentType(contentType)
                            .build()
            );
            
            log.info("Dosya başarıyla yüklendi: {}", objectName);
        } catch (Exception e) {
            log.error("Dosya yükleme hatası: {}", e.getMessage());
            throw new RuntimeException("Dosya yüklenemedi: " + objectName, e);
        }
    }

    /**
     * JSON dosyası yükle
     */
    public void uploadJson(String objectName, String jsonContent) {
        uploadFile(objectName, jsonContent.getBytes(StandardCharsets.UTF_8), "application/json");
    }

    /**
     * Dosya indir
     */
    public InputStream downloadFile(String objectName) {
        try {
            log.info("Dosya indiriliyor: {}", objectName);
            
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
        } catch (Exception e) {
            log.error("Dosya indirme hatası: {}", e.getMessage());
            throw new RuntimeException("Dosya indirilemedi: " + objectName, e);
        }
    }

    /**
     * Dosya sil
     */
    public void deleteFile(String objectName) {
        try {
            log.info("Dosya siliniyor: {}", objectName);
            
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
            
            log.info("Dosya başarıyla silindi: {}", objectName);
        } catch (Exception e) {
            log.error("Dosya silme hatası: {}", e.getMessage());
            throw new RuntimeException("Dosya silinemedi: " + objectName, e);
        }
    }

    /**
     * Dosya listele
     */
    public List<String> listFiles(String prefix) {
        try {
            log.info("Dosyalar listeleniyor: prefix={}", prefix);
            
            List<String> files = new ArrayList<>();
            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(bucketName)
                            .prefix(prefix)
                            .build()
            );

            for (Result<Item> result : results) {
                files.add(result.get().objectName());
            }

            log.info("{} dosya bulundu", files.size());
            return files;
        } catch (Exception e) {
            log.error("Dosya listeleme hatası: {}", e.getMessage());
            throw new RuntimeException("Dosyalar listelenemedi", e);
        }
    }

    /**
     * Dosya var mı kontrol et
     */
    public boolean fileExists(String objectName) {
        try {
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Dosya boyutunu getir
     */
    public long getFileSize(String objectName) {
        try {
            return minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            ).size();
        } catch (Exception e) {
            log.error("Dosya boyutu alınamadı: {}", e.getMessage());
            return -1;
        }
    }
}







