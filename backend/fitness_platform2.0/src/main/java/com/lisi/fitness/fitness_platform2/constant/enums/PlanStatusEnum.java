package com.lisi.fitness.fitness_platform2.constant.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 健身计划状态枚举
 */
@Getter
public enum PlanStatusEnum implements IEnum<String> {
    ON_GOING("进行中"),      // 1-进行中
    COMPLETED("已完成"),     // 2-已完成
    CANCELED("已取消");      // 3-已取消

    private final String description;

    PlanStatusEnum(String description) {
        this.description = description;
    }

    @JsonValue
    public String getJsonValue() {
        return this.name();
    }

    @JsonCreator
    public static PlanStatusEnum fromValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("计划状态值不能为空");
        }
        try {
            return PlanStatusEnum.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            for (PlanStatusEnum status : PlanStatusEnum.values()) {
                if (status.getDescription().equals(value)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("无效的计划状态：" + value);
        }
    }

    @Override
    public String getValue() {
        return this.description;
    }

    public static PlanStatusEnum fromDbValue(String dbValue) {
        return fromValue(dbValue);
    }
}
