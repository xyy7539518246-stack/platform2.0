package com.lisi.fitness.fitness_platform2.constant.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 用户等级/健身等级枚举
 * 适配：1. JSON序列化/反序列化  2. MyBatis-Plus数据库映射
 */
@Getter
public enum GradeEnum implements IEnum<String> { // 实现IEnum接口，指定数据库存储类型为String
    BEGINNER("初级"),
    INTERMEDIATE("中级"),
    ADVANCED("高级"),
    EXPERT("专家");

    // 数据库中实际存储的中文值
    private final String description;

    GradeEnum(String description) {
        this.description = description;
    }

    // ========== JSON序列化适配 ==========
    // 返回枚举常量名（如BEGINNER）作为JSON输出值
    @JsonValue
    public String getJsonValue() { // 注意：方法名避免和IEnum的getValue冲突，改名为getJsonValue
        return this.name();
    }


    // ========== MyBatis-Plus数据库映射适配 ==========
    // 重写IEnum的getValue方法，返回数据库存储的中文值（如初级）
    @Override
    public String getValue() {
        return this.description;
    }
}