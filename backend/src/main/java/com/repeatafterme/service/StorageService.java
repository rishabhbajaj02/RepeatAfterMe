package com.repeatafterme.service;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.annotation.PostConstruct;

import java.util.UUID;

/**
 * Service for managing audio file storage using AWS S3
 */
@Service
@Slf4j
public class StorageService {

    @Value("${aws.s3.bucket-name:repeatafterme-audio}")
    private String bucketName;

    @Value("${aws.s3.region:us-east-1}")
    private String region;

    private S3Client s3Client;

    @PostConstruct
    public void init() {
        try {
            this.s3Client = S3Client.builder()
                    .region(Region.of(region))
                    .credentialsProvider(DefaultCredentialsProvider.create())
                    .build();
            log.info("AWS S3 Client initialized for region: {}", region);
        } catch (Exception e) {
            log.warn("Failed to initialize AWS S3 Client. Application will fail to upload. Error: {}", e.getMessage());
        }
    }

    /**
     * Upload audio file to cloud storage
     */
    public String uploadAudio(byte[] audioData, String language) {
        log.info("Uploading audio file for language: {}, size: {} bytes", language, audioData.length);
        
        if (s3Client == null) {
            log.error("S3 Client not initialized. Returning mock URL.");
            return "https://mock-url.com/audio.mp3";
        }

        // Generate unique filename
        String filename = String.format("%s/%s.mp3", language, UUID.randomUUID());

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(filename)
                    .contentType("audio/mpeg")
                    // Make public readable (optional - better to use pre-signed URLs or CloudFront)
                    // .acl(ObjectCannedACL.PUBLIC_READ) 
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(audioData));

            String url = String.format("https://%s.s3.%s.amazonaws.com/%s", 
                    bucketName, region, filename);

            log.info("Audio uploaded successfully: {}", url);
            return url;

        } catch (S3Exception e) {
            log.error("S3 Upload failed: {}", e.awsErrorDetails().errorMessage());
            throw new RuntimeException("Failed to upload audio to storage", e);
        }
    }

    /**
     * Delete audio file from cloud storage
     */
    public void deleteAudio(String audioUrl) {
        log.info("Deleting audio file: {}", audioUrl);
        
        if (s3Client == null) return;

        try {
            String key = extractKeyFromUrl(audioUrl);
            
            if (key.isEmpty()) {
                log.warn("Could not extract key from URL: {}", audioUrl);
                return;
            }

            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.deleteObject(deleteObjectRequest);
            log.info("Audio deleted successfully from S3");

        } catch (S3Exception e) {
            log.error("S3 Delete failed: {}", e.awsErrorDetails().errorMessage());
        }
    }

    /**
     * Extract S3 key from full URL
     */
    private String extractKeyFromUrl(String url) {
        // Extract the key from URL like: https://bucket.s3.region.amazonaws.com/language/uuid.mp3
        String[] parts = url.split(".amazonaws.com/");
        return parts.length > 1 ? parts[1] : "";
    }
}
