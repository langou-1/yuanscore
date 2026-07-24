package com.yuanscore.common.enums;

import lombok.Getter;

@Getter
public enum ScoreStatusEnum {
    DRAFT(0),
    PUBLISHED(1),
    DELETED(2);

    private final int value;

    ScoreStatusEnum(int value) {
        this.value = value;
    }
}
