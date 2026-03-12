package com.lisi.fitness.fitness_platform2.entity.DTO.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.lisi.fitness.fitness_platform2.constant.enums.PlanStatusEnum;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 健身计划生成响应 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FitnessPlanGenerateResponse {

    /**
     * 计划 ID
     */
    private Long planId;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 用户内计划顺序
     */
    private Integer planOrder;

    /**
     * 计划类型
     */
    private String planType;

    /**
     * 计划状态
     */
    private PlanStatusEnum status;

    /**
     * 健身动作 ID 列表
     */
    private List<Long> exerciseActionIds;

    /**
     * 健身动作 repetition 次数 （与健身动作id一一对应）
     */
    private List<Integer> exerciseActionReps;
    /**
     * 饮食计划 ID 列表
     */
    private List<Long> dietPlanIds;

    /**
     * 每日推荐热量摄入（千卡）
     */
    private Integer dailyCalorieIntake;

    /**
     * BMR（基础代谢率）
     */
    private Double bmr;

    /**
     * TDEE（每日总消耗）
     */
    private Double tdee;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime endTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createTime;

    /**
     * 生成的饮食计划列表
     */
    private List<DietPlanDetailResponse> dietPlans;
}
