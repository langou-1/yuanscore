package com.yuanscore.service.service.impl;

import com.yuanscore.common.exception.BizException;
import com.yuanscore.common.exception.ErrorCode;
import com.yuanscore.service.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@Service
@Primary
@ConditionalOnProperty(name = "storage.type", havingValue = "local")
public class LocalFileStorageServiceImpl implements FileStorageService {

    private final Path basePath;

    public LocalFileStorageServiceImpl(@Value("${storage.local-path:./uploads}") String localPath) {
        this.basePath = Paths.get(localPath).toAbsolutePath();
        try {
            Files.createDirectories(basePath);
        } catch (IOException e) {
            throw new RuntimeException("Cannot create upload directory: " + basePath, e);
        }
    }

    @Override
    public void uploadObject(String key, InputStream inputStream, String contentType, long size) {
        try {
            Path target = basePath.resolve(key);
            Files.createDirectories(target.getParent());
            try (OutputStream os = Files.newOutputStream(target)) {
                inputStream.transferTo(os);
            }
        } catch (IOException e) {
            log.error("Failed to save file: key={}", key, e);
            throw new BizException(ErrorCode.INTERNAL_ERROR, "文件保存失败");
        }
    }

    @Override
    public String getPresignedUrl(String key, int expirySeconds) {
        return "/api/v1/files/" + key;
    }

    @Override
    public InputStream getObject(String key) {
        try {
            Path target = basePath.resolve(key);
            return Files.newInputStream(target);
        } catch (IOException e) {
            log.error("File not found: key={}", key, e);
            throw new BizException(ErrorCode.NOT_FOUND, "文件不存在");
        }
    }

    @Override
    public void deleteObject(String key) {
        try {
            Path target = basePath.resolve(key);
            Files.deleteIfExists(target);
        } catch (IOException e) {
            log.warn("Failed to delete file: key={}", key, e);
        }
    }
}
