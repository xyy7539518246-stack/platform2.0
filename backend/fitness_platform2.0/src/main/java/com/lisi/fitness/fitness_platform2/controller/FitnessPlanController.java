package com.lisi.fitness.fitness_platform2.controller;

import com.lisi.fitness.fitness_platform2.entity.DTO.request.FitnessPlanGenerateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.FitnessPlanGenerateResponse;
import com.lisi.fitness.fitness_platform2.service.FitnessPlanService;
import com.lisi.fitness.fitness_platform2.util.AuthUtil;
import com.lisi.fitness.fitness_platform2.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 健身计划控制器
 * 提供健身计划自动生成等功能
 */
@Slf4j
@RestController
@RequestMapping("/fitnessplan")
public class FitnessPlanController {

    @Autowired
    private FitnessPlanService fitnessPlanService;

    @Autowired
    private AuthUtil authUtil;

    /**
     * 算法自动生成健身计划
     * 只能由用户自己调用，根据用户信息匹配模板
     * JWT 过滤器校验令牌有效性
     */
    @PostMapping("/auto-generate")
    public Result<FitnessPlanGenerateResponse> autoGeneratePlan(
            HttpServletRequest request,
            @RequestBody @Validated FitnessPlanGenerateRequest generateRequest) {

        log.info("=== 收到健身计划自动生成请求 ===");

        Boolean authenticated = authUtil.isAuthenticated(request);
        if (authenticated == null || !authenticated) {
            log.warn("用户未认证，无法生成健身计划");
            return Result.fail("请先登录");
        }

        Long currentUserId = authUtil.getCurrentUserId(request);
        if (currentUserId == null) {
            log.error("无法获取当前用户 ID");
            return Result.fail("无法获取用户信息");
        }

        log.info("当前用户 ID: {}, 计划类型：{}", currentUserId, generateRequest.getPlanType());

        try {
            FitnessPlanGenerateResponse response = fitnessPlanService.autoGeneratePlan(currentUserId, generateRequest);

            log.info("健身计划生成成功：planId={}, planOrder={}, 动作数={}, 饮食方案数={}",
                    response.getPlanId(), response.getPlanOrder(),
                    response.getExerciseActionIds().size(),
                    response.getDietPlans().size());

            return Result.success(response);

        } catch (IllegalArgumentException e) {
            log.error("健身计划生成失败：{}", e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("健身计划生成异常", e);
            return Result.fail("生成失败：" + e.getMessage());
        }
    }
}
