package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

/**
 * 用户分页查询请求 DTO
 */
@Data
public class UserPageRequest {

    /**
     * 当前页码（从 1 开始）
     */
    @Min(value = 1, message = "页码最小值为 1")
    @Max(value = 10000, message = "页码最大值为 10000")
    private Integer current = 1;

    /**
     * 每页大小
     */
    @Min(value = 1, message = "每页最小数量为 1")
    @Max(value = 100, message = "每页最大数量为 100")
    private Integer pageSize = 10;

    /**
     * 用户名（模糊查询）
     */
    private String username;

    /**
     * 手机号（模糊查询）
     */
    private String phone;

    /**
     * 角色（user/admin）
     */
    private String role;

    /**
     * 性别（MALE/FEMALE/UNKNOWN）
     */
    private String gender;

    /**
     * 账号状态（NORMAL/LOCKED/DISABLED）
     */
    private String status;
}
