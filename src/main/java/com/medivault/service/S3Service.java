package com.medivault.service;

import com.amazonaws.HttpMethod; // ✅ CORRECT IMPORT
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.*;
import com.medivault.exception.BadRequestException;
import com.medivault.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class S3Service {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "image/png",
            "image/jpeg"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    private final AmazonS3 amazonS3;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    /* ============================================================
       Upload
       ============================================================ */

    public String uploadFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File cannot be empty");
        }

        validateContentType(file.getContentType());
        validateFileSize(file.getSize());

        String s3Key = generateSafeKey(file.getOriginalFilename());

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(file.getSize());
        metadata.setContentType(file.getContentType());

        try (InputStream inputStream = file.getInputStream()) {

            amazonS3.putObject(bucketName, s3Key, inputStream, metadata);

        } catch (IOException e) {
            throw new BadRequestException("Failed to read file");
        } catch (com.amazonaws.AmazonClientException e) {
            throw new BadRequestException("S3 upload failed: " + e.getMessage());
        }

        return s3Key;
    }

    /* ============================================================
       Download (Direct)
       ============================================================ */

    public S3Object downloadFile(String s3Key) {

        try {
            return amazonS3.getObject(bucketName, s3Key);
        } catch (com.amazonaws.AmazonClientException e) {
            throw new ResourceNotFoundException("File not found");
        }
    }

    /* ============================================================
       Pre-Signed URL (FINAL FIX)
       ============================================================ */

    public String generateDownloadUrl(String s3Key) {

        ensureObjectExists(s3Key);

        Date expiration = new Date(System.currentTimeMillis() + (1000 * 60 * 10)); // 10 mins

        GeneratePresignedUrlRequest request =
                new GeneratePresignedUrlRequest(bucketName, s3Key)
                        .withMethod(HttpMethod.GET) // ✅ FINAL CORRECT
                        .withExpiration(expiration);

        URL url = amazonS3.generatePresignedUrl(request);

        return url.toString();
    }

    /* ============================================================
       Delete
       ============================================================ */

    public void deleteFile(String s3Key) {

        ensureObjectExists(s3Key);

        amazonS3.deleteObject(bucketName, s3Key);
    }

    /* ============================================================
       Helpers
       ============================================================ */

    private void ensureObjectExists(String s3Key) {
        try {
            amazonS3.getObjectMetadata(bucketName, s3Key);
        } catch (com.amazonaws.AmazonClientException e) {
            throw new ResourceNotFoundException("File not found");
        }
    }

    private void validateContentType(String contentType) {

        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BadRequestException("Unsupported file type");
        }
    }

    private void validateFileSize(long size) {

        if (size > MAX_FILE_SIZE) {
            throw new BadRequestException("File exceeds maximum size (10MB)");
        }
    }

    private String generateSafeKey(String originalFilename) {

        String safeName = sanitizeFilename(originalFilename);

        return "records/" + UUID.randomUUID() + "-" + safeName;
    }

    private String sanitizeFilename(String filename) {

        if (filename == null) {
            return "file";
        }

        return filename
                .replaceAll("[^a-zA-Z0-9\\.\\-]", "_")
                .replaceAll("_+", "_");
    }
}