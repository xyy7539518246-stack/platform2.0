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
 * 健身计划摘要响应 DTO
 * 用于在用户信息中返回健身计划列表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FitnessPlanSummaryResponse {

    /**
     * 计划 ID
     */
    private Long planId;

    /**
     * 计划顺序（用户内排序）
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
     * 关联的健身动作 ID 列表
     */
    private List<Long> exerciseActionIds;

    /**
     * 健身动作的重复次数列表
     */
    private List<Integer> exerciseActionReps;

    /**
     * 关联的饮食计划 ID 列表
     */
    private List<Long> dietPlanIds;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createTime;

    /**
     * 关联的饮食计划详情列表
     */
    private List<DietPlanDetailResponse> dietPlans;

    /**
     * 健身动作详情与次数配对列表（新增字段）
     */
    private List<ExerciseActionWithReps> exerciseActionsWithReps;

    /**
     * 健身动作详情与次数配对内部类
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExerciseActionWithReps {
        /**
         * 健身动作详情
         */
        private ExerciseActionDetailResponse action;

        /**
         * 重复次数
         */
        private Integer reps;
    }
}
