package com.lisi.fitness.fitness_platform2.constant.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import org.omg.CORBA.UNKNOWN;

/**
 * 性别枚举
 */

public enum GraderEnum {
    MALE("男"),
    FEMALE("女"),
    UNKNOWN("未知");

    private final String description;

    GraderEnum(String description) {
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
    public static GraderEnum fromValue(String value){
        return GraderEnum.valueOf(value.toUpperCase());
    }

}
