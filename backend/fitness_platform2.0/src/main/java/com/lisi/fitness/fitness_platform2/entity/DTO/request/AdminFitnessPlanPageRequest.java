package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;

/**
 * 管理员分页查询健身计划请求 DTO
 */
@Data
public class AdminFitnessPlanPageRequest {

    /**
     * 页码，默认第 1 页
     */
    private Integer current = 1;

    /**
     * 每页条数，默认 10 条
     */
    private Integer pageSize = 10;

    /**
     * 计划类型（可选，精确查询）
     */
    private String planType;

    /**
     * 计划状态（可选，精确查询）
     */
    private String status;

    /**
     * 归属用户 ID（可选，精确查询）
     */
    private Long userId;

    /**
     * 归属用户姓名（可选，模糊查询）
     */
    private String username;
}
