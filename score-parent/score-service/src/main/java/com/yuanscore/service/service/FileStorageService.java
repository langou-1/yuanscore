package com.yuanscore.service.service;

import java.io.InputStream;

public interface FileStorageService {
    void uploadObject(String key, InputStream inputStream, String contentType, long size);
    String getPresignedUrl(String key, int expirySeconds);
    InputStream getObject(String key);
    void deleteObject(String key);
}
