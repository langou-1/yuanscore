package com.yuanscore.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("score")
public class Score {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String source;

    private String bilibiliUrl;

    private String youtubeUrl;

    private String txtFileKey;

    private Long txtFileSize;

    private String txtFileMd5;

    private String midiFileKey;

    private Long midiFileSize;

    private String midiFileMd5;

    private Long uploaderId;

    private Integer likeCount;

    private Integer collectCount;

    private Integer viewCount;

    private Integer commentCount;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
