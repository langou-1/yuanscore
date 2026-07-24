package com.yuanscore.common.enums;

import lombok.Getter;

@Getter
public enum PlatformEnum {
    QQ("qq"),
    WECHAT("wechat");

    private final String value;

    PlatformEnum(String value) {
        this.value = value;
    }
}
