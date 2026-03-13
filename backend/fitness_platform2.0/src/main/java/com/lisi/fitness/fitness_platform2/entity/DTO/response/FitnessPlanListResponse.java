package com.lisi.fitness.fitness_platform2.entity.DTO.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.lisi.fitness.fitness_platform2.constant.enums.PlanStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 健身计划列表查询响应 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FitnessPlanListResponse {

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Long pages;

    /**
     * 当前页码
     */
    private Integer current;

    /**
     * 每页条数
     */
    private Integer pageSize;

    /**
     * 健身计划列表
     */
    private List<FitnessPlanItemResponse> records;

    /**
     * 健身计划项响应
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FitnessPlanItemResponse {

        /**
         * 计划 ID
         */
        private Long planId;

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
         * 关联的健身动作数量
         */
        private Integer exerciseActionCount;

        /**
         * 关联的饮食计划数量
         */
        private Integer dietPlanCount;
    }
}
