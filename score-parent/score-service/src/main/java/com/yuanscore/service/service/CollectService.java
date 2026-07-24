package com.yuanscore.service.service;

public interface CollectService {
    void collect(Long userId, Long scoreId);
    void uncollect(Long userId, Long scoreId);
    boolean isCollected(Long userId, Long scoreId);
}
