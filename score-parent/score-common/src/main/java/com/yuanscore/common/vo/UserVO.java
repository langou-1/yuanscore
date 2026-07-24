package com.yuanscore.common.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String nickname;
    private String avatarUrl;
    private String platform;
    private String role;
    private LocalDateTime createdAt;
}
