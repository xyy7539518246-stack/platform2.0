package com.lisi.fitness.fitness_platform2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.FitnessPlanGenerateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.FitnessPlanGenerateResponse;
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
}
