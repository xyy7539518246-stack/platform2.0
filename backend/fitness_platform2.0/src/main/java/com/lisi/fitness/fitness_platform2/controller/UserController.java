package com.lisi.fitness.fitness_platform2.controller;

import com.lisi.fitness.fitness_platform2.entity.DTO.request.*;
//import com.lisi.fitness.fitness_platform2.entity.DTO.response.FitnessPlanSummaryResponse;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.*;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.UserLoginResponse;
import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;
import com.lisi.fitness.fitness_platform2.service.UserService;
import com.lisi.fitness.fitness_platform2.service.VerificationCodeService;
import com.lisi.fitness.fitness_platform2.util.JwtUtil;
import com.lisi.fitness.fitness_platform2.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Date;
//import java.util.List;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private VerificationCodeService verificationCodeService;


    @PostMapping("/register")
    public Result<Boolean> register(@RequestBody @Validated UserRegisterRequest request) {
        log.info("=== 收到注册请求 ===");
        log.info("username: {}", request.getUsername());
        log.info("phone: {}", request.getPhone());

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return Result.fail("两次输入的密码不一致");
        }

        // 新增：验证验证码
        try {
            verificationCodeService.verifyCode(
                    request.getPhone(),
                    request.getVerificationCode(),
                    "REGISTER"
            );
        } catch (IllegalArgumentException e) {
            log.error("验证码验证失败：{}", e.getMessage());
            return Result.fail(e.getMessage());
        }

        UserPO user = new UserPO();
        BeanUtils.copyProperties(request, user);

        userService.register(user);
        return Result.success(null);
    }
    @PostMapping("/login")
    public Result<UserLoginResponse> login(@RequestBody @Validated UserLoginRequest request) {
        log.info("=== 收到登录请求 ===");
        log.info("usernameOrPhone: {}", request.getUsername());
        log.info("password: {}", request.getPassword());

        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            log.error("usernameOrPhone 为空或只有空格");
        }
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            log.error("password 为空或只有空格");
        }
        UserPO user = userService.login(request.getUsername(), request.getPassword());
        // 重新从数据库获取用户信息，确保 jwtSecret 是最新的
        UserPO freshUser = userService.getUserById(user.getUserId());
        log.info("用户 {} 登录成功，将生成 Token", freshUser.getUsername());

        String token = jwtUtil.createToken(user.getUsername(), user.getJwtSecret());
        Date expirationDate = jwtUtil.getExpirationDateFromToken(token, user.getJwtSecret());
        LocalDateTime expirationTime = LocalDateTime.ofInstant(
                expirationDate.toInstant(),
                java.time.ZoneId.systemDefault()
        );

        UserLoginResponse response = UserLoginResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .phone(UserLoginResponse.maskPhone(user.getPhone()))
                .email(UserLoginResponse.maskEmail(user.getEmail()))
                .gender(user.getGender())
                .role(user.getRole())
                .grade(user.getGrade())
                .status(user.getStatus())
                .age(user.getAge())
                .height(user.getHeight())
                .weight(user.getWeight())
                .fitnessGoal(user.getFitnessGoal())
                .token(token)
                .tokenType("Bearer")
                .expirationTime(expirationTime)
                .build();

        return Result.success(response);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        log.info("=== 收到登出请求 ===");
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            log.info("用户登出，token 已失效：{}", token.substring(0, Math.min(20, token.length())));
        }
        return Result.success(null);
    }

    @GetMapping("/info/{userId}")
    public Result<UserLoginResponse> getUserInfo(@PathVariable Long userId, HttpServletRequest request) {
        log.info("=== 收到查询用户信息请求 ===");

        Boolean authenticated = (Boolean) request.getAttribute("authenticated");
        if (authenticated == null || !authenticated) {
            return Result.fail("未认证，请先登录");
        }

        Long currentUserId = (Long) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.fail("无法获取当前用户 ID");
        }

        if (!currentUserId.equals(userId)) {
            log.warn("用户 {} 尝试访问其他用户 {} 的信息", currentUserId, userId);
            return Result.fail("无权访问其他用户的信息");
        }

        UserPO user = userService.getUserById(userId);
//        // 查询用户的健身计划列表
//        List<FitnessPlanSummaryResponse> fitnessPlans = userService.getUserFitnessPlans(userId);


        UserLoginResponse response = UserLoginResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .phone(UserLoginResponse.maskPhone(user.getPhone()))
                .email(UserLoginResponse.maskEmail(user.getEmail()))
                .gender(user.getGender())
                .role(user.getRole())
                .grade(user.getGrade())
                .status(user.getStatus())
                .age(user.getAge())
                .height(user.getHeight())
                .weight(user.getWeight())
                .fitnessGoal(user.getFitnessGoal())
                .birthday(user.getBirthday())
                .registerTime(user.getRegisterTime())
                .loginTime(user.getLoginTime())
                .build();

        return Result.success(response);
    }

    @PutMapping("/update")
    public Result<Boolean> updateUser(HttpServletRequest request, @RequestBody @Validated UserUpdateRequest updateRequest) {
        log.info("=== 收到更新用户信息请求 ===");

        Boolean authenticated = (Boolean) request.getAttribute("authenticated");
        if (authenticated == null || !authenticated) {
            return Result.fail("未认证，请先登录");
        }

        Long currentUserId = (Long) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.fail("无法获取当前用户 ID");
        }

        UserPO user = new UserPO();
        BeanUtils.copyProperties(updateRequest, user);
        user.setUserId(currentUserId);

        boolean success = userService.updateUserInfo(currentUserId, user);

        if (success) {
            log.info("用户 {} 更新个人信息成功", currentUserId);
            return Result.success(true);
        } else {
            log.error("用户 {} 更新个人信息失败", currentUserId);
            return Result.fail("更新失败");
        }
    }

    @PostMapping("/reset-password")
    public Result<Boolean> resetPassword(HttpServletRequest request, @RequestBody @Validated UserResetPasswordRequest resetRequest) {
        log.info("=== 收到重置密码请求 ===");

        Boolean authenticated = (Boolean) request.getAttribute("authenticated");
        if (authenticated == null || !authenticated) {
            return Result.fail("未认证，请先登录");
        }

        Long currentUserId = (Long) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.fail("无法获取当前用户 ID");
        }

        if (!resetRequest.getNewPassword().equals(resetRequest.getConfirmPassword())) {
            return Result.fail("两次输入的新密码不一致");
        }

        boolean success = userService.resetPassword(currentUserId, resetRequest.getOldPassword(), resetRequest.getNewPassword());

        if (success) {
            log.info("用户 {} 重置密码成功", currentUserId);
            return Result.success(true);
        } else {
            log.error("用户 {} 重置密码失败", currentUserId);
            return Result.fail("重置失败");
        }
    }
    @PostMapping("/token/refresh")
    public Result<UserLoginResponse> refreshToken(HttpServletRequest  request) {
        log.info("=== 收到刷新 Token 请求 ===");

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Result.fail("Authorization header 不能为空且必须以 Bearer 开头");
        }

        String token = authHeader.substring(7);

        try {
            UserLoginResponse response = userService.refreshToken(token);
            log.info("用户 {} 刷新 Token 成功", response.getUsername());
            return Result.success(response);
        } catch (IllegalArgumentException e) {
            log.error("刷新 Token 失败：{}", e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("刷新 Token 异常", e);
            return Result.fail("刷新失败");
        }
    }

    @PostMapping("/forgot-password")
    public Result<Boolean> forgotPassword(@RequestBody @Validated UserForgotPasswordRequest request) {
        log.info("=== 收到忘记密码请求 ===");
        log.info("account: {}", request.getAccount());

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return Result.fail("两次输入的新密码不一致");
        }

        try {
            // 先验证验证码
            verificationCodeService.verifyCode(
                    request.getAccount(),
                    request.getVerificationCode(),
                    "FORGOT_PASSWORD"
            );

            // 验证码正确后，才执行密码重置
            boolean success = userService.forgotPassword(request.getAccount(), request.getNewPassword());
            return Result.success(success);
        } catch (IllegalArgumentException e) {
            log.error("忘记密码失败：{}", e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("忘记密码异常", e);
            return Result.fail("找回密码失败");
        }
    }
}
