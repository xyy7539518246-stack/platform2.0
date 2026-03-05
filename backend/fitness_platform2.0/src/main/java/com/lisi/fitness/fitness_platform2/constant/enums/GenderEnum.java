package com.lisi.fitness.fitness_platform2.constant.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.annotation.JsonCreator.Mode;

/**
 * 性别枚举
 * 修复：1. 解决JSON反序列化字符串不匹配问题  2. 适配MyBatis-Plus数据库映射  3. 保留原有JSON逻辑
 */
public enum GenderEnum implements IEnum<String> {
    MALE("男"),      // 男性
    FEMALE("女"),    // 女性
    UNKNOWN("未知"); // 未知

    private final String description;

    GenderEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    // ========== JSON序列化（返回枚举名，如MALE/FEMALE，保留原有逻辑） ==========
    @JsonValue
    public String getJsonValue() {
        return this.name();
    }

    // ========== JSON反序列化（核心修复：添加mode = Mode.DELEGATING） ==========
    @JsonCreator(mode = Mode.DELEGATING) // 关键：指定委托模式，支持字符串参数解析
    public static GenderEnum fromValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return UNKNOWN; // 空值默认返回未知
        }
        try {
            // 支持枚举名（如MALE/male）
            return GenderEnum.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            // 支持中文描述（如男/女）
            for (GenderEnum gender : GenderEnum.values()) {
                if (gender.getDescription().equals(value)) {
                    return gender;
                }
            }
            // 匹配失败返回未知（或抛异常，根据业务选择）
            return UNKNOWN;
            // 若需要严格校验：throw new IllegalArgumentException("无效的性别值：" + value);
        }
    }

    // ========== MyBatis-Plus数据库映射（适配数据库中文值） ==========
    @Override
    public String getValue() {
        return this.description;
    }

}