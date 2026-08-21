package com.blogapp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;

@Service
public class R2Service {

    private final S3Client s3Client; // Note: using S3Client instead of S3Presigner for direct server-side upload

    @Value("${cloudflare.r2.bucket-name}")
    private String bucketName;

    public R2Service(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    public String uploadFile(MultipartFile file) {
        String uniqueFileName = "blogs/" + System.currentTimeMillis() + "_" + file.getOriginalFilename();

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(uniqueFileName)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(putObjectRequest,
                    RequestBody.fromBytes(file.getBytes()));

            // Return the public URL or file path to save in your database
            // (Make sure your R2 bucket has public access or custom domain enabled,
            // or return the file key depending on how you display images)
            return "https://pub-8f9a3e26109a45a2990d5e3ee8029076.r2.dev/" + uniqueFileName;

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file to R2", e);
        }
    }
}