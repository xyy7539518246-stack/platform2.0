package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;
import javax.validation.constraints.NotNull;

/**
 * 健身计划自动生成请求 DTO
 */
@Data
public class FitnessPlanGenerateRequest {

    /**
     * 计划类型
     * 例如："减脂计划"、"增肌计划"、"维持计划"
     */
    @NotNull(message = "计划类型不能为空")
    private String planType;

    /**
     * 偏好器械（可选）
     * 例如："杠铃"、"哑铃"、"无器械"
     */
    private String preferredEquipment;

    /**
     * 偏好肌群（可选）
     * 例如："胸大肌"、"背阔肌"、"腿部"
     */
    private String preferredMuscle;

    /**
     * 每周训练天数（可选，默认根据等级自动分配）
     * 范围：3-6 天
     */
    private Integer trainingDaysPerWeek;

    /**
     * 计划开始时间（可选，默认为当前时间）
     */
    private java.time.LocalDateTime startTime;

    /**
     * 计划结束时间（可选，默认为开始时间 +30 天）
     */
    private java.time.LocalDateTime endTime;
}
