package com.lisi.fitness.fitness_platform2.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.UserPageRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.AdminUserDetailResponse;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.FitnessPlanSummaryResponse;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.UserLoginResponse;
import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;

import java.util.List;

/**
 * 用户服务接口
 */

public interface UserService extends IService<UserPO> {
    boolean register(UserPO userPO);
    boolean addAdmin(UserPO userPO);
    UserPO findByUsername(String username);
    UserPO findByPhone(String phone);
    UserPO findByEmail(String email);
    UserPO login(String usernameOrPhone, String password);
    UserPO getUserById(Long userId);
    boolean updateUserInfo(Long userId, UserPO userPO);
    boolean resetPassword(Long userId, String oldPassword, String newPassword);
    UserLoginResponse refreshToken(String token);

    /**
     * 分页查询用户列表
     * @param request 分页查询参数
     * @return 分页结果
     */
    Page<UserPO> pageUsers(UserPageRequest request);
    /**
     * 查询用户的健身计划列表（按 planOrder 排序）
     * @param userId 用户 ID
     * @return 健身计划摘要列表
     */
    List<FitnessPlanSummaryResponse> getUserFitnessPlans(Long userId);
    /**
     * 发送验证码
     */
    boolean forgotPassword(String account, String newPassword);
    /**
     * 根据 ID 查询用户详情（管理员专用）
     * @param userId 用户 ID
     * @return 用户详情
     */
    AdminUserDetailResponse getUserDetail(Long userId);

}