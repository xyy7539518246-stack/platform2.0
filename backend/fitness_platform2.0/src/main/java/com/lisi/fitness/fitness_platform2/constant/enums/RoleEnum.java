package com.lisi.fitness.fitness_platform2.constant.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 角色枚举
 */
public enum RoleEnum {
    USER("user"),
    ADMIN("admin");

    private final String value;

    RoleEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @JsonValue
    public String toJsonValue() {
        return this.name();
    }

    @JsonCreator
    public static RoleEnum fromValue(String value) {
        return RoleEnum.valueOf(value.toUpperCase());
    }
}
