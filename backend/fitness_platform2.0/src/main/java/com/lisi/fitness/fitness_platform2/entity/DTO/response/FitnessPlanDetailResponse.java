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
 * 健身计划详情响应 DTO
 * 用于返回单个健身计划的完整信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FitnessPlanDetailResponse {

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
     * 计划名称
     */
    private String planName;

    /**
     * 计划类型
     */
    private String planType;

    /**
     * 计划周期（周）
     */
    private Integer duration;

    /**
     * 难度等级 (1-初级，2-中级，3-高级)
     */
    private Integer difficulty;

    /**
     * 计划状态
     */
    private PlanStatusEnum status;

    /**
     * 打卡次数
     */
    private Integer checkInTimes;

    /**
     * 健身动作 ID 列表
     */
    private List<Long> exerciseActionIds;

    /**
     * 健身动作重复次数列表
     */
    private List<Integer> exerciseActionReps;

    /**
     * 饮食计划 ID 列表
     */
    private List<Long> dietPlanIds;

    /**
     * 创建者
     */
    private String creator;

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
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime updateTime;

    /**
     * 关联的饮食计划详情列表
     */
    private List<DietPlanDetailResponse> dietPlans;

    /**
     * 健身动作详情与次数配对列表
     */
    private List<FitnessPlanSummaryResponse.ExerciseActionWithReps> exerciseActionsWithReps;
}