package com.lisi.fitness.fitness_platform2.entity.DTO.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExerciseActionDetailResponse {
    // 核心标识
    private Long actionId;

    // 基础信息
    private String name;
    private Integer difficulty;
    private String targetMuscle;

    // 缺失的重要字段
    private String secondaryMuscle;  // 辅助肌群
    private String equipment;        // 所需器械
    private Double caloriesPerHour;  // 每小时消耗卡路里
    private Integer status;           // 状态 (启用/禁用)
    private String description;       // 动作描述
    private String imageUrl;          // 演示图片URL

    // 时间信息
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
