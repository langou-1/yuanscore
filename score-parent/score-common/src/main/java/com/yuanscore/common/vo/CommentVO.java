package com.yuanscore.common.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentVO {
    private Long id;
    private Long scoreId;
    private UserBriefVO user;
    private String content;
    private LocalDateTime createdAt;
}
