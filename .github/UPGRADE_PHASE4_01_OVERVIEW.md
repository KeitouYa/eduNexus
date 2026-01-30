# Phase 4: 后端 S3 改造 - Part 1: 概述与技术设计

> 本文档是 Phase 4 的第 1 部分，包含目标、技术设计和架构说明

---

## 4.1 目标

- 将阿里云 OSS 替换为 AWS S3
- 实现 Presigned URL 机制，前端直传文件到 S3
- 后端不再处理文件流，仅生成签名 URL
- 编写数据迁移脚本，迁移现有 OSS 文件到 S3

## 4.2 技术对比

| 特性 | 阿里云 OSS（旧） | AWS S3（新） |
|------|------------------|--------------|
| SDK | aliyun-oss-java-sdk | aws-java-sdk-s3 / S3Client |
| 上传方式 | 后端代理上传 | Presigned URL 直传 |
| 访问控制 | STS Token | Presigned URL (有效期) |
| 文件访问 | 公开 URL / 签名 URL | Presigned URL |
| 成本 | 按流量计费 | 按存储+请求计费 |

## 4.3 Presigned URL 工作流程

```
┌─────────────┐     1. 请求上传URL      ┌─────────────┐
│   Frontend  │ ──────────────────────> │   Backend   │
│   (React)   │                         │  (Spring)   │
└─────────────┘                         └─────────────┘
       │                                       │
       │                                       │ 2. 生成 Presigned URL
       │                                       │    (PUT, 15分钟有效)
       │     3. 返回 Presigned URL             │
       │ <─────────────────────────────────────┘
       │
       │ 4. 直接上传文件到 S3 (PUT)
       │
       ▼
┌─────────────┐
│   AWS S3    │
│   Bucket    │
└─────────────┘
       │
       │ 5. 上传成功，返回文件 Key
       │
       ▼
┌─────────────┐     6. 保存文件信息      ┌─────────────┐
│   Frontend  │ ──────────────────────> │   Backend   │
│             │     (fileKey, name)     │             │
└─────────────┘                         └─────────────┘
```

## 4.4 S3 Bucket 设计

### Bucket 结构

```
edunexus-files/
├── materials/           # 课程资料
│   └── {courseId}/
│       └── {uuid}_{filename}
├── homework/            # 作业附件
│   └── {homeworkId}/
│       └── {uuid}_{filename}
├── submissions/         # 学生提交
│   └── {homeworkId}/
│       └── {userId}_{uuid}_{filename}
└── avatars/             # 用户头像
    └── {userId}_{uuid}.{ext}
```

### Bucket Policy

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Sid": "AllowPresignedUrlAccess",
      "Effect": "Allow",
      "Principal": "*",
      "Action": ["s3:GetObject", "s3:PutObject"],
      "Resource": "arn:aws:s3:::edunexus-files/*",
      "Condition": {
        "StringEquals": {
          "s3:authType": "REST-QUERY-STRING"
        }
      }
    }
  ]
}
```

### CORS 配置

```json
[
  {
    "AllowedHeaders": ["*"],
    "AllowedMethods": ["GET", "PUT", "POST", "DELETE", "HEAD"],
    "AllowedOrigins": ["http://localhost:3000", "https://edunexus.com"],
    "ExposeHeaders": ["ETag"],
    "MaxAgeSeconds": 3000
  }
]
```

## 4.5 API 设计

### 新增 API 端点

| API | 方法 | 端点 | 说明 |
|-----|------|------|------|
| 获取上传 URL | POST | `/s3/presigned-url/upload` | 生成 PUT presigned URL |
| 获取下载 URL | GET | `/s3/presigned-url/download` | 生成 GET presigned URL |
| 删除文件 | DELETE | `/s3/file` | 删除 S3 文件 |

### 请求/响应格式

**获取上传 URL:**
```typescript
// Request
POST /s3/presigned-url/upload
{
  "fileName": "homework.pdf",
  "contentType": "application/pdf",
  "category": "materials",  // materials | homework | submissions | avatars
  "referenceId": "123"      // courseId | homeworkId | userId
}

// Response
{
  "code": 200,
  "data": {
    "uploadUrl": "https://edunexus-files.s3.amazonaws.com/materials/123/uuid_homework.pdf?X-Amz-...",
    "fileKey": "materials/123/uuid_homework.pdf",
    "expiresIn": 900
  }
}
```

**获取下载 URL:**
```typescript
// Request
GET /s3/presigned-url/download?fileKey=materials/123/uuid_homework.pdf

// Response
{
  "code": 200,
  "data": {
    "downloadUrl": "https://edunexus-files.s3.amazonaws.com/materials/123/uuid_homework.pdf?X-Amz-...",
    "expiresIn": 3600
  }
}
```

## 4.6 依赖配置

### Maven 依赖 (pom.xml)

```xml
<!-- 移除阿里云 OSS -->
<!--
<dependency>
    <groupId>com.aliyun.oss</groupId>
    <artifactId>aliyun-sdk-oss</artifactId>
    <version>3.15.0</version>
</dependency>
-->

<!-- 添加 AWS S3 SDK v2 -->
<dependency>
    <groupId>software.amazon.awssdk</groupId>
    <artifactId>s3</artifactId>
    <version>2.21.0</version>
</dependency>

<dependency>
    <groupId>software.amazon.awssdk</groupId>
    <artifactId>s3-transfer-manager</artifactId>
    <version>2.21.0</version>
</dependency>
```

### 配置文件 (application.yml)

```yaml
# 移除阿里云 OSS 配置
# aliyun:
#   oss:
#     endpoint: oss-cn-hangzhou.aliyuncs.com
#     accessKeyId: xxx
#     accessKeySecret: xxx
#     bucketName: xxx

# 添加 AWS S3 配置
aws:
  s3:
    region: ap-northeast-1
    bucket-name: edunexus-files
    access-key-id: ${AWS_ACCESS_KEY_ID}
    secret-access-key: ${AWS_SECRET_ACCESS_KEY}
    presigned-url-expiration:
      upload: 900      # 上传 URL 有效期 15 分钟
      download: 3600   # 下载 URL 有效期 1 小时
```

---

**下一部分**: [Part 2: 后端实现](./UPGRADE_PHASE4_02_BACKEND.md)
