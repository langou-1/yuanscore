package com.yuanscore.common.dto;

import lombok.Data;

@Data
public class ScoreQueryDTO {
    private String keyword;
    private String tag;
    private String sort = "latest";
    private Integer page = 1;
    private Integer size = 20;
}
