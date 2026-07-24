package com.yuanscore.common.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ScoreVO {
    private Long id;
    private String title;
    private String source;
    private List<String> tags;
    private String bilibiliUrl;
    private String youtubeUrl;
    private String txtFileKey;
    private Long txtFileSize;
    private String midiFileKey;
    private Long midiFileSize;
    private UserBriefVO uploader;
    private Integer likeCount;
    private Integer collectCount;
    private Integer viewCount;
    private Integer commentCount;
    private Boolean liked;
    private Boolean collected;
    private LocalDateTime createdAt;
}
