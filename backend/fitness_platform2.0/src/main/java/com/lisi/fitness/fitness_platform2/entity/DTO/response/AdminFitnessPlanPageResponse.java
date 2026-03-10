package com.lisi.fitness.fitness_platform2.entity.DTO.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.List;

/**
 * 管理员查询健身计划列表分页响应 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminFitnessPlanPageResponse {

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
    private List<AdminFitnessPlanItemResponse> records;
}
