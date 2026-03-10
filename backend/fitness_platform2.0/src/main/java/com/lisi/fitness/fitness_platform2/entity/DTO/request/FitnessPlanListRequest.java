package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

/**
 * 健身计划列表查询请求 DTO
 */
@Data
public class FitnessPlanListRequest {

    /**
     * 页码，默认第 1 页
     */
    @Min(value = 1, message = "页码不能小于 1")
    @Max(value = 1000, message = "页码不能大于 1000")
    private Integer current = 1;

    /**
     * 每页条数，默认 10 条
     */
    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 100, message = "每页条数不能大于 100")
    private Integer pageSize = 10;

    /**
     * 计划状态筛选（可选）
     */
    private String status;

    /**
     * 计划类型筛选（可选）
     */
    private String planType;
}
