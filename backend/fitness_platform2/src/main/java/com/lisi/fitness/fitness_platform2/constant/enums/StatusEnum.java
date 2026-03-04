package com.lisi.fitness.fitness_platform2.constant.enums;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 账号状态枚举
 */

public enum StatusEnum {
    NORMAL("正常"),
    LOCKED("锁定"),
    DISABLED("禁用");

    private final String description;

    StatusEnum(String description) {
        this.description = description;
    }
    public String getDescription() {
        return description;
    }
    @JsonValue
    public String getValue() {
        return this.name();
    }

    @JsonCreator
    public static StatusEnum fromValue(String value) {
        return StatusEnum.valueOf(value.toUpperCase());
    }
}
