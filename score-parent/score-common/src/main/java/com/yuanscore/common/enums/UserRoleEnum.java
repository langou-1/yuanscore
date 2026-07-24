package com.yuanscore.common.enums;

import lombok.Getter;

@Getter
public enum UserRoleEnum {
    USER("user"),
    ADMIN("admin");

    private final String value;

    UserRoleEnum(String value) {
        this.value = value;
    }
}
