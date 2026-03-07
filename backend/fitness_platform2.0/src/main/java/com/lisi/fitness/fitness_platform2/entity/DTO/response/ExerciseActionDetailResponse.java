package com.lisi.fitness.fitness_platform2.entity.DTO.response;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 健身动作详情响应对象
 * 用于返回给前端的健身动作信息，包含所有字段
 */
@Data
public class ExerciseActionDetailResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    private Long actionId;

    /**
     * 动作名称
     */
    private String name;

    /**
     * 难度等级
     */
    private Integer difficulty;

    /**
     * 目标肌群
     */
    private String targetMuscle;

    /**
     * 辅助肌群
     */
    private String secondaryMuscle;

    /**
     * 所需器械
     */
    private String equipment;

    /**
     * 每小时消耗卡路里
     */
    private Double caloriesPerHour;

    /**
     * 动作描述
     */
    private String description;

    /**
     * 演示图片 URL
     */
    private String imageUrl;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
