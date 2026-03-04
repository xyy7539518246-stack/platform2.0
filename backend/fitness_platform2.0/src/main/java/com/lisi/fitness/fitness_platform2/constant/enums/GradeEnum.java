package com.lisi.fitness.fitness_platform2.constant.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 用户等级/健身等级枚举
 */

public enum GradeEnum {
    BEGINNER("初级"),
    INTERMEDIATE("中级"),
    ADVANCED("高级"),
    EXPERT("专家");

    private final String description;

    GradeEnum(String description) {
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
    public static GradeEnum fromValue(String value) {
        return GradeEnum.valueOf(value.toUpperCase());
    }
}
