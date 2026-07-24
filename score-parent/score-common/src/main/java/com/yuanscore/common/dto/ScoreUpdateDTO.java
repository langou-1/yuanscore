package com.yuanscore.common.dto;

import lombok.Data;

import java.util.List;

@Data
public class ScoreUpdateDTO {
    private String title;
    private String source;
    private List<String> tags;
    private String bilibiliUrl;
    private String youtubeUrl;
}
