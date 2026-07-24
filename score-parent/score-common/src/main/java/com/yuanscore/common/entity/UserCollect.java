package com.yuanscore.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_collect")
public class UserCollect {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long scoreId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
