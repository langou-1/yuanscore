package com.yuanscore.service.service;

public interface LikeService {
    void like(Long userId, Long scoreId);
    void unlike(Long userId, Long scoreId);
    boolean isLiked(Long userId, Long scoreId);
}
