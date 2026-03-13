package com.lisi.fitness.fitness_platform2.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.AdminFitnessPlanPageRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.FitnessPlanGenerateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.FitnessPlanListRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.FitnessPlanUpdateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.AdminFitnessPlanItemResponse;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.FitnessPlanDetailResponse;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.FitnessPlanGenerateResponse;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.FitnessPlanListResponse;
import com.lisi.fitness.fitness_platform2.entity.PO.FitnessPlanPO;

/**
 * 健身计划业务逻辑层接口
 */
public interface FitnessPlanService extends IService<FitnessPlanPO> {

    /**
     * 根据用户信息自动生成健身计划
     * @param userId 用户 ID
     * @param request 生成请求参数
     * @return 生成的健身计划信息
     */
    FitnessPlanGenerateResponse autoGeneratePlan(Long userId, FitnessPlanGenerateRequest request);
    /**
     * 删除健身计划（逻辑删除，状态改为已取消）
     * @param userId 当前用户 ID
     * @param planId 计划 ID
     * @return 删除结果
     */
    boolean deletePlan(Long userId, Long planId);

    /**
     * 查询单个健身计划详情
     * @param currentUserId 当前用户 ID
     * @param planId 计划 ID
     * @param isAdmin 是否为管理员
     * @return 健身计划详情
     */
    FitnessPlanDetailResponse getPlanDetail(Long currentUserId, Long planId, boolean isAdmin);

    /**
     * 管理员分页查询所有健身计划
     * @param request 分页查询参数
     * @return 分页结果
     */
    Page<AdminFitnessPlanItemResponse> pageAllPlans(AdminFitnessPlanPageRequest request);
    /**
     * 用户分页查询自己的健身计划列表
     * @param userId 用户 ID
     * @param request 查询参数
     * @return 分页结果
     */
    Page<FitnessPlanListResponse.FitnessPlanItemResponse> pageUserPlans(Long userId, FitnessPlanListRequest request);

    /**
     * 用户健身计划打卡
     * @param userId 当前用户 ID
     * @param planId 计划 ID
     * @return 打卡结果（true-成功，false-失败）
     */
    boolean checkIn(Long userId, Long planId);

    /**
     * 更新健身计划
     * @param currentUserId 当前用户 ID
     * @param isAdmin 是否为管理员
     * @param request 更新请求参数
     * @return 更新结果（true-成功，false-失败）
     */
    boolean updatePlan(Long currentUserId, boolean isAdmin, FitnessPlanUpdateRequest request);
}