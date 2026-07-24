package com.yuanscore.common.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ScoreBriefVO {
    private Long id;
    private String title;
    private String source;
    private List<String> tags;
    private UserBriefVO uploader;
    private Integer likeCount;
    private Integer collectCount;
    private Integer viewCount;
    private LocalDateTime createdAt;
}
