package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

/**
 * 健身计划更新请求 DTO
 */
@Data
public class FitnessPlanUpdateRequest {

    /**
     * 计划 ID
     */
    @NotNull(message = "计划 ID 不能为空")
    private Long planId;

    /**
     * 计划名称
     */
    @NotNull(message = "计划名称不能为空")
    private String planName;

    /**
     * 计划类型
     */
    @NotNull(message = "计划类型不能为空")
    private String planType;

    /**
     * 状态
     */
    @NotNull(message = "状态不能为空")
    private String status;

    /**
     * 周期（周）
     */
    @NotNull(message = "周期不能为空")
    @Min(value = 1, message = "周期最小为 1 周")
    @Max(value = 52, message = "周期最大为 52 周")
    private Integer duration;

    /**
     * 难度等级 (1-初级，2-中级，3-高级)
     */
    @NotNull(message = "难度等级不能为空")
    @Min(value = 1, message = "难度等级最小为 1")
    @Max(value = 3, message = "难度等级最大为 3")
    private Integer difficulty;

    /**
     * 健身目标
     */
    private String fitnessGoal;
}
