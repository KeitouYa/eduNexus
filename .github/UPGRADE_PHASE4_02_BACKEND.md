# Phase 4: 后端 S3 改造 - Part 2: 后端实现

> 本文档是 Phase 4 的第 2 部分，包含 S3 配置类、服务层和控制器实现

---

## 4.7 S3 配置类

### S3Properties.java

```java
package com.gdut.education.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "aws.s3")
public class S3Properties {
    private String region;
    private String bucketName;
    private String accessKeyId;
    private String secretAccessKey;
    private PresignedUrlExpiration presignedUrlExpiration = new PresignedUrlExpiration();

    @Data
    public static class PresignedUrlExpiration {
        private int upload = 900;    // 15 minutes
        private int download = 3600; // 1 hour
    }
}
```

### S3Config.java

```java
package com.gdut.education.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Configuration
@RequiredArgsConstructor
public class S3Config {

    private final S3Properties s3Properties;

    @Bean
    public S3Client s3Client() {
        return S3Client.builder()
                .region(Region.of(s3Properties.getRegion()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(
                                s3Properties.getAccessKeyId(),
                                s3Properties.getSecretAccessKey()
                        )
                ))
                .build();
    }

    @Bean
    public S3Presigner s3Presigner() {
        return S3Presigner.builder()
                .region(Region.of(s3Properties.getRegion()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(
                                s3Properties.getAccessKeyId(),
                                s3Properties.getSecretAccessKey()
                        )
                ))
                .build();
    }
}
```

---

## 4.8 S3 服务层

### S3Service.java

```java
package com.gdut.education.service;

import com.gdut.education.config.S3Properties;
import com.gdut.education.pojo.vo.PresignedUrlResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class S3Service {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final S3Properties s3Properties;

    /**
     * 生成上传 Presigned URL
     */
    public PresignedUrlResponse generateUploadUrl(
            String fileName,
            String contentType,
            String category,
            String referenceId
    ) {
        // 生成唯一文件 Key
        String fileKey = generateFileKey(category, referenceId, fileName);

        // 创建 PutObject 请求
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(fileKey)
                .contentType(contentType)
                .build();

        // 生成 Presigned URL
        int expirationSeconds = s3Properties.getPresignedUrlExpiration().getUpload();
        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofSeconds(expirationSeconds))
                .putObjectRequest(putObjectRequest)
                .build();

        String presignedUrl = s3Presigner.presignPutObject(presignRequest)
                .url()
                .toString();

        log.info("Generated upload URL for file: {}", fileKey);

        return PresignedUrlResponse.builder()
                .uploadUrl(presignedUrl)
                .fileKey(fileKey)
                .expiresIn(expirationSeconds)
                .build();
    }

    /**
     * 生成下载 Presigned URL
     */
    public PresignedUrlResponse generateDownloadUrl(String fileKey) {
        // 检查文件是否存在
        if (!doesObjectExist(fileKey)) {
            throw new RuntimeException("File not found: " + fileKey);
        }

        // 创建 GetObject 请求
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(fileKey)
                .build();

        // 生成 Presigned URL
        int expirationSeconds = s3Properties.getPresignedUrlExpiration().getDownload();
        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofSeconds(expirationSeconds))
                .getObjectRequest(getObjectRequest)
                .build();

        String presignedUrl = s3Presigner.presignGetObject(presignRequest)
                .url()
                .toString();

        log.info("Generated download URL for file: {}", fileKey);

        return PresignedUrlResponse.builder()
                .downloadUrl(presignedUrl)
                .fileKey(fileKey)
                .expiresIn(expirationSeconds)
                .build();
    }

    /**
     * 删除文件
     */
    public void deleteFile(String fileKey) {
        DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(fileKey)
                .build();

        s3Client.deleteObject(deleteRequest);
        log.info("Deleted file: {}", fileKey);
    }

    /**
     * 检查文件是否存在
     */
    public boolean doesObjectExist(String fileKey) {
        try {
            HeadObjectRequest headRequest = HeadObjectRequest.builder()
                    .bucket(s3Properties.getBucketName())
                    .key(fileKey)
                    .build();
            s3Client.headObject(headRequest);
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }

    /**
     * 生成文件 Key
     * 格式: {category}/{referenceId}/{uuid}_{filename}
     */
    private String generateFileKey(String category, String referenceId, String fileName) {
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        String sanitizedFileName = sanitizeFileName(fileName);
        return String.format("%s/%s/%s_%s", category, referenceId, uuid, sanitizedFileName);
    }

    /**
     * 清理文件名，移除特殊字符
     */
    private String sanitizeFileName(String fileName) {
        return fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
```

---

## 4.9 DTO 和 VO

### PresignedUrlRequest.java

```java
package com.gdut.education.pojo.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class PresignedUrlRequest {
    @NotBlank(message = "fileName is required")
    private String fileName;

    @NotBlank(message = "contentType is required")
    private String contentType;

    @NotBlank(message = "category is required")
    private String category;  // materials | homework | submissions | avatars

    @NotBlank(message = "referenceId is required")
    private String referenceId;
}
```

### PresignedUrlResponse.java

```java
package com.gdut.education.pojo.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PresignedUrlResponse {
    private String uploadUrl;
    private String downloadUrl;
    private String fileKey;
    private Integer expiresIn;
}
```

---

## 4.10 控制器

### S3Controller.java

```java
package com.gdut.education.controller;

import com.gdut.education.pojo.dto.PresignedUrlRequest;
import com.gdut.education.pojo.vo.PresignedUrlResponse;
import com.gdut.education.result.Result;
import com.gdut.education.service.S3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/s3")
@RequiredArgsConstructor
public class S3Controller {

    private final S3Service s3Service;

    /**
     * 获取上传 Presigned URL
     */
    @PostMapping("/presigned-url/upload")
    public Result<PresignedUrlResponse> getUploadUrl(
            @Valid @RequestBody PresignedUrlRequest request
    ) {
        PresignedUrlResponse response = s3Service.generateUploadUrl(
                request.getFileName(),
                request.getContentType(),
                request.getCategory(),
                request.getReferenceId()
        );
        return Result.success(response);
    }

    /**
     * 获取下载 Presigned URL
     */
    @GetMapping("/presigned-url/download")
    public Result<PresignedUrlResponse> getDownloadUrl(
            @RequestParam String fileKey
    ) {
        PresignedUrlResponse response = s3Service.generateDownloadUrl(fileKey);
        return Result.success(response);
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/file")
    public Result<Void> deleteFile(@RequestParam String fileKey) {
        s3Service.deleteFile(fileKey);
        return Result.success(null);
    }
}
```

---

**下一部分**: [Part 3: 前端集成与数据迁移](./UPGRADE_PHASE4_03_MIGRATION.md)
