package com.lisi.fitness.fitness_platform2.constant.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 角色枚举
 * 适配：1. JSON序列化/反序列化  2. MyBatis-Plus数据库映射
 */
@Getter
public enum RoleEnum implements IEnum<String> { // 实现IEnum接口适配数据库
    USER("user"),   // 普通用户
    ADMIN("admin"); // 管理员

    // 数据库中实际存储的值（如user/admin）
    private final String value;

    RoleEnum(String value) {
        this.value = value;
    }

    // ========== JSON序列化适配 ==========
    // 返回枚举常量名（USER/ADMIN）作为JSON输出值，保持原有逻辑
    @JsonValue
    public String toJsonValue() {
        return this.name();
    }

    // ========== JSON反序列化适配 ==========
    @JsonCreator
    public static RoleEnum fromValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return USER;
        }
        try {
            // 先尝试匹配枚举常量名（如USER/user）
            return RoleEnum.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            // 匹配失败则尝试匹配数据库存储值（如user/admin）
            for (RoleEnum role : RoleEnum.values()) {
                if (role.name().equalsIgnoreCase(value) ||
                        role.getValue().equals(value)) {
                    return role;
                }
            }
            throw new IllegalArgumentException("无效的角色值：" + value);
        }
    }

    // ========== MyBatis-Plus数据库映射适配 ==========
    // 重写IEnum的getValue方法，返回数据库存储值（user/admin）
    @Override
    public String getValue() {
        return this.value;
    }

    // 可选：从数据库值反向解析（复用已有逻辑）
    public static RoleEnum fromDbValue(String dbValue) {
        return fromValue(dbValue);
    }
}