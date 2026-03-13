package com.lisi.fitness.fitness_platform2.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.FitnessPlanGenerateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.FitnessPlanListRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.FitnessPlanUpdateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.FitnessPlanDetailResponse;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.FitnessPlanGenerateResponse;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.FitnessPlanListResponse;
import com.lisi.fitness.fitness_platform2.service.FitnessPlanService;
import javax.servlet.http.HttpServletRequest;
import com.lisi.fitness.fitness_platform2.util.AuthUtil;
import com.lisi.fitness.fitness_platform2.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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

    /**
     * 查询单个健身计划详情
     * 权限控制：
     * - 普通用户只能查询自己的计划（JWT 校验 userId 匹配）
     * - 管理员可以查询所有计划（JWT 校验 role=admin）
     *
     * @param request HTTP 请求
     * @param planId 计划 ID
     * @return 健身计划详情
     */
    @GetMapping("/{planId}")
    public Result<FitnessPlanDetailResponse> getPlanDetail(
            HttpServletRequest request,
            @PathVariable Long planId) {

        log.info("=== 收到查询健身计划详情请求 ===");
        log.info("planId: {}", planId);

        // 1. 验证用户是否已登录
        Boolean authenticated = authUtil.isAuthenticated(request);
        if (authenticated == null || !authenticated) {
            log.warn("用户未认证，无法查询健身计划");
            return Result.fail("请先登录");
        }

        // 2. 获取当前用户 ID 和角色信息
        Long currentUserId = authUtil.getCurrentUserId(request);
        if (currentUserId == null) {
            log.error("无法获取当前用户 ID");
            return Result.fail("无法获取用户信息");
        }

        // 3. 判断是否为管理员
        boolean isAdmin = authUtil.isAdmin(request);

        log.info("当前用户 ID: {}, 是否为管理员：{}, 要查询的计划 ID: {}",
                currentUserId, isAdmin, planId);

        try {
            // 4. 调用业务逻辑查询（会校验权限）
            FitnessPlanDetailResponse response = fitnessPlanService.getPlanDetail(
                    currentUserId, planId, isAdmin);

            log.info("健身计划查询成功：planId={}, userId={}, 动作数={}, 饮食计划数={}",
                    response.getPlanId(),
                    response.getUserId(),
                    response.getExerciseActionsWithReps() != null ? response.getExerciseActionsWithReps().size() : 0,
                    response.getDietPlans() != null ? response.getDietPlans().size() : 0);

            return Result.success(response);

        } catch (IllegalArgumentException e) {
            log.error("健身计划查询失败：{}", e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("健身计划查询异常", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }
    /**
     * 健身计划打卡
     * 权限控制：
     * - 仅用户本人可以打卡自己的计划
     * - JWT 过滤器校验令牌有效性及 userId 匹配
     * - 一天仅一次打卡，超时不可打卡
     *
     * @param request HTTP 请求
     * @param planId 计划 ID
     * @return 打卡结果
     */
    @PostMapping("/check-in/{planId}")
    public Result<Boolean> checkIn(
            HttpServletRequest request,
            @PathVariable Long planId) {

        log.info("=== 收到健身计划打卡请求 ===");
        log.info("planId: {}", planId);

        // 1. 验证用户是否已登录
        Boolean authenticated = authUtil.isAuthenticated(request);
        if (authenticated == null || !authenticated) {
            log.warn("用户未认证，无法打卡");
            return Result.fail("请先登录");
        }

        // 2. 获取当前用户 ID
        Long currentUserId = authUtil.getCurrentUserId(request);
        if (currentUserId == null) {
            log.error("无法获取当前用户 ID");
            return Result.fail("无法获取用户信息");
        }

        log.info("当前用户 ID: {}, 要打卡的计划 ID: {}", currentUserId, planId);

        try {
            // 3. 调用业务逻辑打卡
            boolean success = fitnessPlanService.checkIn(currentUserId, planId);

            if (success) {
                log.info("健身计划打卡成功：planId={}, userId={}", planId, currentUserId);
                return Result.success(true);
            } else {
                log.warn("健身计划打卡失败：planId={}, userId={}", planId, currentUserId);
                return Result.fail("打卡失败");
            }

        } catch (IllegalArgumentException e) {
            log.error("健身计划打卡失败：{}", e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("健身计划打卡异常", e);
            return Result.fail("打卡失败：" + e.getMessage());
        }
    }
    /**
     * 删除健身计划
     * 逻辑删除，状态改为已取消
     * JWT 过滤器校验令牌有效性及 userId 匹配
     * 用户仅能删除自身计划
     */
    @DeleteMapping("/delete/{planId}")
    public Result<Boolean> deletePlan(
            HttpServletRequest request,
            @PathVariable Long planId) {

        log.info("=== 收到删除健身计划请求 ===");
        log.info("planId: {}", planId);

        // 1. 验证用户是否已登录
        Boolean authenticated = authUtil.isAuthenticated(request);
        if (authenticated == null || !authenticated) {
            log.warn("用户未认证，无法删除健身计划");
            return Result.fail("请先登录");
        }

        // 2. 获取当前用户 ID
        Long currentUserId = authUtil.getCurrentUserId(request);
        if (currentUserId == null) {
            log.error("无法获取当前用户 ID");
            return Result.fail("无法获取用户信息");
        }

        log.info("当前用户 ID: {}, 要删除的计划 ID: {}", currentUserId, planId);

        try {
            // 3. 调用业务逻辑删除（会校验计划归属）
            boolean success = fitnessPlanService.deletePlan(currentUserId, planId);

            if (success) {
                log.info("健身计划删除成功：planId={}, userId={}", planId, currentUserId);
                return Result.success(true);
            } else {
                log.warn("健身计划删除失败：planId={}, userId={}", planId, currentUserId);
                return Result.fail("删除失败");
            }

        } catch (IllegalArgumentException e) {
            log.error("健身计划删除失败：{}", e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("健身计划删除异常", e);
            return Result.fail("删除失败：" + e.getMessage());
        }
    }
    /**
     * 用户分页查询自己的健身计划列表
     * 支持分页、排序、条件筛选
     * JWT 过滤器校验令牌有效性，用户仅能查询自己的计划
     *
     * @param request HTTP 请求
     * @param listRequest 查询参数
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result<FitnessPlanListResponse> listUserPlans(
            HttpServletRequest request,
            @Validated FitnessPlanListRequest listRequest) {

        log.info("=== 收到查询健身计划列表请求 ===");
        log.info("current: {}, pageSize: {}, planType: {}, status: {}",
                listRequest.getCurrent(), listRequest.getPageSize(),
                listRequest.getPlanType(), listRequest.getStatus());

        // 1. 验证用户是否已登录
        Boolean authenticated = authUtil.isAuthenticated(request);
        if (authenticated == null || !authenticated) {
            log.warn("用户未认证，无法查询健身计划列表");
            return Result.fail("请先登录");
        }

        // 2. 获取当前用户 ID
        Long currentUserId = authUtil.getCurrentUserId(request);
        if (currentUserId == null) {
            log.error("无法获取当前用户 ID");
            return Result.fail("无法获取用户信息");
        }

        log.info("当前用户 ID: {}, 查询健身计划列表", currentUserId);

        try {
            // 3. 调用业务逻辑进行分页查询
            Page<FitnessPlanListResponse.FitnessPlanItemResponse> planPage =
                    fitnessPlanService.pageUserPlans(currentUserId, listRequest);

            // 4. 构建响应对象
            FitnessPlanListResponse response = FitnessPlanListResponse.builder()
                    .total(planPage.getTotal())
                    .pages(planPage.getPages())
                    .current((int) planPage.getCurrent())
                    .pageSize((int) planPage.getSize())
                    .records(planPage.getRecords())
                    .build();

            log.info("健身计划列表查询成功：userId={}, total={}, pages={}, records={}",
                    currentUserId, response.getTotal(), response.getPages(), response.getRecords().size());

            return Result.success(response);

        } catch (IllegalArgumentException e) {
            log.error("健身计划列表查询失败：{}", e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("健身计划列表查询异常", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }
    /**
     * 更新健身计划
     * 权限控制：
     * - 普通用户只能更新自己的计划
     * - 管理员可以更新所有计划
     * - JWT 过滤器校验令牌有效性
     *
     * @param request HTTP 请求
     * @param updateRequest 更新请求参数
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result<Boolean> updatePlan(
            HttpServletRequest request,
            @RequestBody @Validated FitnessPlanUpdateRequest updateRequest) {

        log.info("=== 收到更新健身计划请求 ===");
        log.info("planId: {}", updateRequest.getPlanId());

        // 1. 验证用户是否已登录
        Boolean authenticated = authUtil.isAuthenticated(request);
        if (authenticated == null || !authenticated) {
            log.warn("用户未认证，无法更新健身计划");
            return Result.fail("请先登录");
        }

        // 2. 获取当前用户 ID 和角色信息
        Long currentUserId = authUtil.getCurrentUserId(request);
        if (currentUserId == null) {
            log.error("无法获取当前用户 ID");
            return Result.fail("无法获取用户信息");
        }

        // 3. 判断是否为管理员
        boolean isAdmin = authUtil.isAdmin(request);

        log.info("当前用户 ID: {}, 是否为管理员：{}, 要更新的计划 ID: {}",
                currentUserId, isAdmin, updateRequest.getPlanId());

        try {
            // 4. 调用业务逻辑更新
            boolean success = fitnessPlanService.updatePlan(currentUserId, isAdmin, updateRequest);

            if (success) {
                log.info("健身计划更新成功：planId={}", updateRequest.getPlanId());
                return Result.success(true);
            } else {
                log.warn("健身计划更新失败：planId={}", updateRequest.getPlanId());
                return Result.fail("更新失败");
            }

        } catch (IllegalArgumentException e) {
            log.error("健身计划更新失败：{}", e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("健身计划更新异常", e);
            return Result.fail("更新失败：" + e.getMessage());
        }
    }
}
