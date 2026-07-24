package com.yuanscore.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CommentCreateDTO {
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 2000, message = "评论内容最多2000字")
    private String content;
}
