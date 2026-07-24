package com.yuanscore.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("score_tag")
public class ScoreTag {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long scoreId;

    private Long tagId;
}
