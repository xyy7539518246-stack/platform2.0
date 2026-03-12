package com.lisi.fitness.fitness_platform2.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lisi.fitness.fitness_platform2.constant.enums.RoleEnum;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.AdminAddRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.AdminFitnessPlanPageRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.UserPageRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.*;
import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;
import com.lisi.fitness.fitness_platform2.service.FitnessPlanService;
import com.lisi.fitness.fitness_platform2.service.UserService;
import com.lisi.fitness.fitness_platform2.util.AuthUtil;
import com.lisi.fitness.fitness_platform2.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 管理员控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthUtil authUtil;

    @Autowired
    private FitnessPlanService fitnessPlanService;

    /**
     * 管理员添加其他管理员
     */
    @PostMapping("/add")
    public Result<Boolean> addAdmin(HttpServletRequest request, @RequestBody @Validated AdminAddRequest requestDTO) {

        String errorMessage = authUtil.validateAdminPermission(request);
        if (errorMessage != null) {
            log.warn("添加管理员失败：权限校验不通过 - {}", errorMessage);
            return Result.fail(errorMessage);
        }

        if (!requestDTO.getPassword().equals(requestDTO.getConfirmPassword())) {
//            log.warn("添加管理员失败：两次密码不一致 - 用户名：{}", requestDTO.getUsername());
            return Result.fail("两次输入的密码不一致");
        }

        UserPO admin = new UserPO();
        BeanUtils.copyProperties(requestDTO, admin);


        try {
            boolean success = userService.addAdmin(admin);
            if (success) {
//                log.info("管理员 {} 成功添加新管理员 {}", authUtil.getCurrentUserId(request), requestDTO.getUsername());
                return Result.success(true);
            } else {
//                log.error("添加管理员失败：userService.addAdmin 返回 false - 用户名：{}", requestDTO.getUsername());
                return Result.fail("添加失败：用户名/手机号已存在或数据库操作异常");
            }
        } catch (Exception e) {
//            log.error("添加管理员异常 - 用户名：{}", requestDTO.getUsername(), e);
            return Result.fail("添加失败：" + e.getMessage());
        }
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/user/list")
    public Result<UserPageResponse> listUsers(HttpServletRequest request, @Validated UserPageRequest pageRequest) {
        log.info("=== 收到分页查询用户列表请求 ===");
        log.info("current: {}, pageSize: {}", pageRequest.getCurrent(), pageRequest.getPageSize());
        log.info("username: {}, phone: {}, role: {}",
                pageRequest.getUsername(), UserLoginResponse.maskPhone(pageRequest.getPhone()), pageRequest.getRole());

        String errorMessage = authUtil.validateAdminPermission(request);
        if (errorMessage != null) {
            return Result.fail(errorMessage);
        }

        try {
            Page<UserPO> userPage = userService.pageUsers(pageRequest);
            UserPageResponse response = UserPageResponse.fromPage(userPage);

            log.info("分页查询成功，总记录数：{}, 总页数：{}", response.getTotal(), response.getPages());
            return Result.success(response);
        } catch (Exception e) {
            log.error("分页查询用户列表失败", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }
    /**
     * 根据 ID 查询用户详情
     * 管理员权限：可以查询任意用户详情
     */
    @GetMapping("/user/{userId}")
    public Result<AdminUserDetailResponse> getUserDetail(
            HttpServletRequest request,
            @PathVariable Long userId) {

        log.info("=== 收到管理员查询用户详情请求 ===");
        log.info("userId: {}", userId);

        // 1. 验证管理员权限
        String errorMessage = authUtil.validateAdminPermission(request);
        if (errorMessage != null) {
            log.warn("管理员权限验证失败：{}", errorMessage);
            return Result.fail(errorMessage);
        }

        try {
            // 2. 调用业务逻辑查询用户详情
            AdminUserDetailResponse response = userService.getUserDetail(userId);

            log.info("管理员查询用户详情成功：userId={}, username={}",
                    response.getUserId(), response.getUsername());

            return Result.success(response);

        } catch (IllegalArgumentException e) {
            log.error("管理员查询用户详情失败：{}", e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("管理员查询用户详情异常", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }
    /**
     * 分页查询所有用户健身计划
     * 支持分页筛选，JWT 过滤器校验令牌有效性及 role=admin 权限
     * 仅查询不可修改/创建
     */
    @GetMapping("/fitnessplan/list")
    public Result<AdminFitnessPlanPageResponse> listFitnessPlans(
            HttpServletRequest request,
            AdminFitnessPlanPageRequest pageRequest) {

        log.info("=== 收到管理员分页查询健身计划列表请求 ===");
        log.info("current: {}, pageSize: {}", pageRequest.getCurrent(), pageRequest.getPageSize());
        log.info("planType: {}, status: {}, userId: {}, username: {}",
                pageRequest.getPlanType(), pageRequest.getStatus(),
                pageRequest.getUserId(), pageRequest.getUsername());

        // 1. 验证管理员权限
        String errorMessage = authUtil.validateAdminPermission(request);
        if (errorMessage != null) {
            log.warn("管理员权限验证失败：{}", errorMessage);
            return Result.fail(errorMessage);
        }

        try {
            // 2. 调用业务逻辑进行分页查询
            Page<AdminFitnessPlanItemResponse> planPage = fitnessPlanService.pageAllPlans(pageRequest);

            // 3. 构建分页响应
            AdminFitnessPlanPageResponse response = AdminFitnessPlanPageResponse.builder()
                    .total(planPage.getTotal())
                    .pages(planPage.getPages())
                    .current((int) planPage.getCurrent())
                    .pageSize((int) planPage.getSize())
                    .records(planPage.getRecords())
                    .build();

            log.info("管理员查询健身计划列表成功：total={}, pages={}, records={}",
                    response.getTotal(), response.getPages(), response.getRecords().size());

            return Result.success(response);

        } catch (Exception e) {
            log.error("管理员查询健身计划列表失败", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

}
