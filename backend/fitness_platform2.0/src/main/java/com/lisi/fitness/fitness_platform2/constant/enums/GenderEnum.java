package com.lisi.fitness.fitness_platform2.constant.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 性别枚举
 */

public enum GenderEnum {
    MALE("男"),
    FEMALE("女"),
    UNKNOWN("未知");

    private final String description;

    GenderEnum(String description) {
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
    public static GenderEnum fromValue(String value){
        return GenderEnum.valueOf(value.toUpperCase());
    }

}
