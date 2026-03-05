package com.lisi.fitness.fitness_platform2.constant.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 账号状态枚举
 * 适配：1. JSON序列化/反序列化  2. MyBatis-Plus数据库映射
 */
@Getter
public enum StatusEnum implements IEnum<String> { // 实现IEnum接口适配数据库
    NORMAL("正常"),   // 正常
    LOCKED("锁定"),   // 锁定
    DISABLED("禁用"); // 禁用

    // 数据库中实际存储的中文值（正常/锁定/禁用）
    private final String description;

    StatusEnum(String description) {
        this.description = description;
    }

    // ========== JSON序列化适配 ==========
    // 返回枚举常量名（NORMAL/LOCKED/DISABLED）作为JSON输出值，保持原有逻辑
    @JsonValue
    public String getJsonValue() { // 方法名改为getJsonValue，避免和IEnum的getValue冲突
        return this.name();
    }

    // ========== JSON反序列化适配 ==========
    @JsonCreator
    public static StatusEnum fromValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("账号状态值不能为空");
        }
        try {
            // 先尝试匹配枚举常量名（如NORMAL/normal）
            return StatusEnum.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            // 匹配失败则尝试匹配中文描述（如正常/锁定/禁用）
            for (StatusEnum status : StatusEnum.values()) {
                if (status.getDescription().equals(value)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("无效的账号状态：" + value);
        }
    }

    // ========== MyBatis-Plus数据库映射适配 ==========
    // 重写IEnum的getValue方法，返回数据库存储的中文值（正常/锁定/禁用）
    @Override
    public String getValue() {
        return this.description;
    }

    // 可选：从数据库值反向解析
    public static StatusEnum fromDbValue(String dbValue) {
        return fromValue(dbValue);
    }
}