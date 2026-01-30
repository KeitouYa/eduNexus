package com.gdut.education.constant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @Classname OssConstant
 * @Description Aliyun OSS Configuration - reads from application.properties
 * @Author 吴明慧
 * @Date 2022/10/15 15:49
 * @Version 1.0
 */
@Component
public class OssConstant {

    public static String accessId;
    public static String accessKey;
    public static String endpoint;
    public static String bucket;

    @Value("${aliyun.oss.access-id}")
    public void setAccessId(String accessId) {
        OssConstant.accessId = accessId;
    }

    @Value("${aliyun.oss.access-key}")
    public void setAccessKey(String accessKey) {
        OssConstant.accessKey = accessKey;
    }

    @Value("${aliyun.oss.endpoint}")
    public void setEndpoint(String endpoint) {
        OssConstant.endpoint = endpoint;
    }

    @Value("${aliyun.oss.bucket}")
    public void setBucket(String bucket) {
        OssConstant.bucket = bucket;
    }
}