package com.lisi.fitness.fitness_platform2.entity.DTO.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.lisi.fitness.fitness_platform2.constant.enums.PlanStatusEnum;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 管理员查询健身计划列表项响应 DTO
 * 包含归属者的详细信息（ID 和姓名）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminFitnessPlanItemResponse {

    /**
     * 计划 ID
     */
    private Long planId;

    /**
     * 归属用户 ID
     */
    private Long userId;

    /**
     * 归属用户姓名
     */
    private String username;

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
     * 创建者
     */
    private String creator;

    /**
     * 计划开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime startTime;

    /**
     * 计划结束时间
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
     * 关联健身动作数量
     */
    private Integer exerciseActionCount;

    /**
     * 关联饮食计划数量
     */
    private Integer dietPlanCount;
}
