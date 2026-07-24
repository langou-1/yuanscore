package com.yuanscore.service.service.impl;

import com.yuanscore.common.exception.BizException;
import com.yuanscore.common.exception.ErrorCode;
import com.yuanscore.service.config.MinioConfig;
import com.yuanscore.service.service.FileStorageService;
import io.minio.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class MinioFileStorageServiceImpl implements FileStorageService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    @Override
    public void uploadObject(String key, InputStream inputStream, String contentType, long size) {
        try {
            ensureBucketExists();
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioConfig.getBucket())
                            .object(key)
                            .stream(inputStream, size, -1)
                            .contentType(contentType)
                            .build()
            );
        } catch (Exception e) {
            log.error("Failed to upload file to MinIO: key={}", key, e);
            throw new BizException(ErrorCode.INTERNAL_ERROR, "文件上传失败");
        }
    }

    @Override
    public String getPresignedUrl(String key, int expirySeconds) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(minioConfig.getBucket())
                            .object(key)
                            .method(Method.GET)
                            .expiry(expirySeconds)
                            .build()
            );
        } catch (Exception e) {
            log.error("Failed to generate presigned URL: key={}", key, e);
            throw new BizException(ErrorCode.INTERNAL_ERROR, "文件下载失败");
        }
    }

    @Override
    public InputStream getObject(String key) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minioConfig.getBucket())
                            .object(key)
                            .build()
            );
        } catch (Exception e) {
            log.error("Failed to read file from MinIO: key={}", key, e);
            throw new BizException(ErrorCode.NOT_FOUND, "文件不存在");
        }
    }

    @Override
    public void deleteObject(String key) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(minioConfig.getBucket())
                            .object(key)
                            .build()
            );
        } catch (Exception e) {
            log.warn("Failed to delete file from MinIO: key={}", key, e);
        }
    }

    private void ensureBucketExists() throws Exception {
        boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(minioConfig.getBucket()).build()
        );
        if (!exists) {
            minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(minioConfig.getBucket()).build()
            );
        }
    }
}
