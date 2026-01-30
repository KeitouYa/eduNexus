# Phase 4: 后端 S3 改造 - Part 3: 前端集成与数据迁移

> 本文档是 Phase 4 的第 3 部分，包含前端 S3 上传组件、数据迁移脚本和验收测试

---

## 4.11 前端 S3 上传组件

### src/api/s3.api.ts

```typescript
import apiClient from './client';

export interface PresignedUrlRequest {
  fileName: string;
  contentType: string;
  category: 'materials' | 'homework' | 'submissions' | 'avatars';
  referenceId: string;
}

export interface PresignedUrlResponse {
  uploadUrl?: string;
  downloadUrl?: string;
  fileKey: string;
  expiresIn: number;
}

export const s3Api = {
  getUploadUrl: async (request: PresignedUrlRequest): Promise<PresignedUrlResponse> => {
    const response = await apiClient.post('/s3/presigned-url/upload', request);
    return response.data.data;
  },

  getDownloadUrl: async (fileKey: string): Promise<PresignedUrlResponse> => {
    const response = await apiClient.get('/s3/presigned-url/download', {
      params: { fileKey },
    });
    return response.data.data;
  },

  deleteFile: async (fileKey: string): Promise<void> => {
    await apiClient.delete('/s3/file', { params: { fileKey } });
  },

  // 直接上传文件到 S3
  uploadToS3: async (uploadUrl: string, file: File): Promise<void> => {
    await fetch(uploadUrl, {
      method: 'PUT',
      body: file,
      headers: {
        'Content-Type': file.type,
      },
    });
  },
};
```

### src/components/shared/S3FileUpload.tsx

```typescript
import { useState, useRef } from 'react';
import { CloudArrowUpIcon, XMarkIcon } from '@heroicons/react/24/outline';
import { s3Api, PresignedUrlRequest } from '@/api/s3.api';

interface Props {
  category: PresignedUrlRequest['category'];
  referenceId: string;
  onUploadComplete: (fileKey: string, fileName: string) => void;
  accept?: string;
  maxSizeMB?: number;
}

export default function S3FileUpload({
  category,
  referenceId,
  onUploadComplete,
  accept = '*',
  maxSizeMB = 50,
}: Props) {
  const [uploading, setUploading] = useState(false);
  const [progress, setProgress] = useState(0);
  const [error, setError] = useState('');
  const [fileName, setFileName] = useState('');
  const inputRef = useRef<HTMLInputElement>(null);

  const handleFileSelect = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    // 验证文件大小
    if (file.size > maxSizeMB * 1024 * 1024) {
      setError(`File size must be less than ${maxSizeMB}MB`);
      return;
    }

    setError('');
    setFileName(file.name);
    setUploading(true);
    setProgress(0);

    try {
      // 1. 获取 Presigned URL
      const { uploadUrl, fileKey } = await s3Api.getUploadUrl({
        fileName: file.name,
        contentType: file.type || 'application/octet-stream',
        category,
        referenceId,
      });

      setProgress(30);

      // 2. 上传文件到 S3
      await s3Api.uploadToS3(uploadUrl!, file);

      setProgress(100);

      // 3. 回调通知上传完成
      onUploadComplete(fileKey, file.name);
    } catch (err) {
      console.error('Upload failed:', err);
      setError('Upload failed. Please try again.');
    } finally {
      setUploading(false);
    }
  };

  const handleClear = () => {
    setFileName('');
    setProgress(0);
    setError('');
    if (inputRef.current) {
      inputRef.current.value = '';
    }
  };

  return (
    <div className="w-full">
      <div
        onClick={() => !uploading && inputRef.current?.click()}
        className={`
          border-2 border-dashed rounded-lg p-6 text-center cursor-pointer
          transition-colors duration-200
          ${uploading ? 'border-primary-300 bg-primary-50' : 'border-gray-300 hover:border-primary-500'}
          ${error ? 'border-red-300 bg-red-50' : ''}
        `}
      >
        <input
          ref={inputRef}
          type="file"
          accept={accept}
          onChange={handleFileSelect}
          className="hidden"
          disabled={uploading}
        />

        <CloudArrowUpIcon className="w-10 h-10 mx-auto text-gray-400" />

        {uploading ? (
          <div className="mt-2">
            <p className="text-sm text-primary-600">Uploading {fileName}...</p>
            <div className="mt-2 w-full bg-gray-200 rounded-full h-2">
              <div
                className="bg-primary-600 h-2 rounded-full transition-all duration-300"
                style={{ width: `${progress}%` }}
              />
            </div>
          </div>
        ) : fileName ? (
          <div className="mt-2 flex items-center justify-center gap-2">
            <span className="text-sm text-gray-600">{fileName}</span>
            <button
              onClick={(e) => { e.stopPropagation(); handleClear(); }}
              className="p-1 hover:bg-gray-200 rounded"
            >
              <XMarkIcon className="w-4 h-4" />
            </button>
          </div>
        ) : (
          <p className="mt-2 text-sm text-gray-600">
            Click to upload (max {maxSizeMB}MB)
          </p>
        )}

        {error && <p className="mt-2 text-sm text-red-500">{error}</p>}
      </div>
    </div>
  );
}
```

---

## 4.12 数据迁移脚本

### migrate-oss-to-s3.py

```python
#!/usr/bin/env python3
"""
阿里云 OSS 到 AWS S3 数据迁移脚本
使用方法: python migrate-oss-to-s3.py --dry-run  # 预览模式
         python migrate-oss-to-s3.py              # 执行迁移
"""

import os
import sys
import argparse
import logging
from concurrent.futures import ThreadPoolExecutor, as_completed

import oss2
import boto3
from botocore.exceptions import ClientError

# 配置日志
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

# 阿里云 OSS 配置
OSS_ACCESS_KEY_ID = os.environ.get('OSS_ACCESS_KEY_ID')
OSS_ACCESS_KEY_SECRET = os.environ.get('OSS_ACCESS_KEY_SECRET')
OSS_ENDPOINT = os.environ.get('OSS_ENDPOINT', 'oss-cn-hangzhou.aliyuncs.com')
OSS_BUCKET_NAME = os.environ.get('OSS_BUCKET_NAME')

# AWS S3 配置
AWS_ACCESS_KEY_ID = os.environ.get('AWS_ACCESS_KEY_ID')
AWS_SECRET_ACCESS_KEY = os.environ.get('AWS_SECRET_ACCESS_KEY')
AWS_REGION = os.environ.get('AWS_REGION', 'ap-northeast-1')
S3_BUCKET_NAME = os.environ.get('S3_BUCKET_NAME', 'edunexus-files')

# 迁移配置
MAX_WORKERS = 10
CHUNK_SIZE = 5 * 1024 * 1024  # 5MB


def get_oss_client():
    """创建 OSS 客户端"""
    auth = oss2.Auth(OSS_ACCESS_KEY_ID, OSS_ACCESS_KEY_SECRET)
    return oss2.Bucket(auth, OSS_ENDPOINT, OSS_BUCKET_NAME)


def get_s3_client():
    """创建 S3 客户端"""
    return boto3.client(
        's3',
        region_name=AWS_REGION,
        aws_access_key_id=AWS_ACCESS_KEY_ID,
        aws_secret_access_key=AWS_SECRET_ACCESS_KEY
    )


def list_oss_objects(oss_bucket, prefix=''):
    """列出 OSS 中的所有对象"""
    objects = []
    for obj in oss2.ObjectIterator(oss_bucket, prefix=prefix):
        objects.append({
            'key': obj.key,
            'size': obj.size,
            'last_modified': obj.last_modified
        })
    return objects


def migrate_object(oss_bucket, s3_client, obj_key, dry_run=False):
    """迁移单个对象"""
    try:
        if dry_run:
            logger.info(f"[DRY-RUN] Would migrate: {obj_key}")
            return True, obj_key

        # 从 OSS 下载
        result = oss_bucket.get_object(obj_key)
        content = result.read()

        # 上传到 S3
        s3_client.put_object(
            Bucket=S3_BUCKET_NAME,
            Key=obj_key,
            Body=content,
            ContentType=result.headers.get('Content-Type', 'application/octet-stream')
        )

        logger.info(f"Migrated: {obj_key}")
        return True, obj_key

    except Exception as e:
        logger.error(f"Failed to migrate {obj_key}: {e}")
        return False, obj_key


def main():
    parser = argparse.ArgumentParser(description='Migrate files from Aliyun OSS to AWS S3')
    parser.add_argument('--dry-run', action='store_true', help='Preview without actual migration')
    parser.add_argument('--prefix', default='', help='Only migrate objects with this prefix')
    args = parser.parse_args()

    # 验证环境变量
    required_vars = [
        'OSS_ACCESS_KEY_ID', 'OSS_ACCESS_KEY_SECRET', 'OSS_BUCKET_NAME',
        'AWS_ACCESS_KEY_ID', 'AWS_SECRET_ACCESS_KEY'
    ]
    missing = [v for v in required_vars if not os.environ.get(v)]
    if missing:
        logger.error(f"Missing environment variables: {', '.join(missing)}")
        sys.exit(1)

    # 初始化客户端
    oss_bucket = get_oss_client()
    s3_client = get_s3_client()

    # 列出所有对象
    logger.info(f"Listing objects in OSS bucket: {OSS_BUCKET_NAME}")
    objects = list_oss_objects(oss_bucket, prefix=args.prefix)
    logger.info(f"Found {len(objects)} objects to migrate")

    if not objects:
        logger.info("No objects to migrate")
        return

    # 并行迁移
    success_count = 0
    failed_objects = []

    with ThreadPoolExecutor(max_workers=MAX_WORKERS) as executor:
        futures = {
            executor.submit(migrate_object, oss_bucket, s3_client, obj['key'], args.dry_run): obj
            for obj in objects
        }

        for future in as_completed(futures):
            success, key = future.result()
            if success:
                success_count += 1
            else:
                failed_objects.append(key)

    # 输出结果
    logger.info(f"\n{'='*50}")
    logger.info(f"Migration {'preview' if args.dry_run else 'completed'}")
    logger.info(f"Total: {len(objects)}, Success: {success_count}, Failed: {len(failed_objects)}")

    if failed_objects:
        logger.warning(f"Failed objects: {failed_objects}")


if __name__ == '__main__':
    main()
```

---

## 4.13 数据库更新

需要更新存储文件 URL 的字段，将 OSS URL 替换为 S3 fileKey：

```sql
-- 更新 material 表
-- 旧格式: https://bucket.oss-cn-hangzhou.aliyuncs.com/path/file.pdf
-- 新格式: materials/{courseId}/{uuid}_{filename}

-- 备份原数据
CREATE TABLE material_backup AS SELECT * FROM material;

-- 更新 URL 格式（示例，需根据实际情况调整）
UPDATE material
SET url = CONCAT('materials/', course_id, '/', SUBSTRING_INDEX(url, '/', -1))
WHERE url LIKE '%oss%';

-- 更新 homework 表的附件字段
UPDATE homework
SET attachment = CONCAT('homework/', id, '/', SUBSTRING_INDEX(attachment, '/', -1))
WHERE attachment LIKE '%oss%' AND attachment IS NOT NULL;

-- 更新 submit_homework 表
UPDATE submit_homework
SET attachment = CONCAT('submissions/', homework_id, '/', user_id, '_', SUBSTRING_INDEX(attachment, '/', -1))
WHERE attachment LIKE '%oss%' AND attachment IS NOT NULL;
```

---

## 4.14 验收标准

| 序号 | 验收项 | 验收方法 | 预期结果 |
|------|--------|----------|----------|
| 1 | S3 配置正确 | 启动应用无报错 | S3Client Bean 创建成功 |
| 2 | 获取上传 URL | 调用 API | 返回有效的 Presigned URL |
| 3 | 文件上传 | 前端直传 S3 | 文件成功上传到 S3 Bucket |
| 4 | 获取下载 URL | 调用 API | 返回可访问的下载链接 |
| 5 | 文件删除 | 调用删除 API | S3 中文件被删除 |
| 6 | 数据迁移 | 运行迁移脚本 | OSS 文件全部迁移到 S3 |
| 7 | 旧功能兼容 | 测试资料上传/下载 | 功能正常工作 |

---

## 4.15 测试验证步骤

```bash
# 1. 配置环境变量
export AWS_ACCESS_KEY_ID=your_access_key
export AWS_SECRET_ACCESS_KEY=your_secret_key
export AWS_REGION=ap-northeast-1

# 2. 启动后端服务
cd EducationOnlineDemo
mvn spring-boot:run

# 3. 测试获取上传 URL
curl -X POST http://localhost:8080/s3/presigned-url/upload \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "fileName": "test.pdf",
    "contentType": "application/pdf",
    "category": "materials",
    "referenceId": "1"
  }'

# 4. 使用返回的 URL 上传文件
curl -X PUT "<presigned_url>" \
  -H "Content-Type: application/pdf" \
  --data-binary @test.pdf

# 5. 测试获取下载 URL
curl "http://localhost:8080/s3/presigned-url/download?fileKey=materials/1/xxx_test.pdf" \
  -H "Authorization: Bearer <token>"

# 6. 运行数据迁移（预览模式）
export OSS_ACCESS_KEY_ID=xxx
export OSS_ACCESS_KEY_SECRET=xxx
export OSS_BUCKET_NAME=xxx
python migrate-oss-to-s3.py --dry-run

# 7. 执行实际迁移
python migrate-oss-to-s3.py
```

---

## 4.16 预计文件变更

```
修改文件:
├── EducationOnlineDemo/pom.xml                    # 更新依赖
├── EducationOnlineDemo/src/main/resources/
│   └── application.yml                            # S3 配置

新增文件:
├── EducationOnlineDemo/src/main/java/com/gdut/education/
│   ├── config/
│   │   ├── S3Config.java
│   │   └── S3Properties.java
│   ├── service/
│   │   └── S3Service.java
│   ├── controller/
│   │   └── S3Controller.java
│   └── pojo/
│       ├── dto/PresignedUrlRequest.java
│       └── vo/PresignedUrlResponse.java
├── frontend/src/api/s3.api.ts
├── frontend/src/components/shared/S3FileUpload.tsx
└── scripts/migrate-oss-to-s3.py

删除文件:
├── EducationOnlineDemo/src/main/java/.../OssController.java
├── EducationOnlineDemo/src/main/java/.../OssService.java
└── EducationOnlineDemo/src/main/java/.../OssConfig.java
```

---

## 4.17 常见问题排查

| 问题 | 可能原因 | 解决方案 |
|------|----------|----------|
| Presigned URL 403 | CORS 未配置 | 检查 S3 Bucket CORS 设置 |
| 上传超时 | 文件过大 | 使用分片上传或增加超时时间 |
| 签名过期 | URL 有效期太短 | 调整 presigned-url-expiration 配置 |
| 迁移失败 | 网络问题 | 检查网络，使用重试机制 |
| 权限不足 | IAM 策略问题 | 检查 AWS IAM 用户权限 |

---

**返回**: [Phase 4 概述](./UPGRADE_PHASE4_01_OVERVIEW.md)
