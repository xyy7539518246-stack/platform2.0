package com.lisi.fitness.fitness_platform2.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lisi.fitness.fitness_platform2.constant.enums.GradeEnum;
import com.lisi.fitness.fitness_platform2.constant.enums.RoleEnum;
import com.lisi.fitness.fitness_platform2.constant.enums.StatusEnum;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.UserPageRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.*;
import com.lisi.fitness.fitness_platform2.entity.PO.DietPlanPO;
import com.lisi.fitness.fitness_platform2.entity.PO.ExerciseActionPO;
import com.lisi.fitness.fitness_platform2.entity.PO.FitnessPlanPO;
import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;
import com.lisi.fitness.fitness_platform2.mapper.UserMapper;
import com.lisi.fitness.fitness_platform2.service.DietPlanService;
import com.lisi.fitness.fitness_platform2.service.ExerciseActionService;
import com.lisi.fitness.fitness_platform2.service.FitnessPlanService;
import com.lisi.fitness.fitness_platform2.service.UserService;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lisi.fitness.fitness_platform2.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, UserPO> implements UserService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    @Lazy
    private FitnessPlanService fitnessPlanService;

    @Autowired
    @Lazy
    private DietPlanService dietPlanService;

    @Autowired
    @Lazy
    private ExerciseActionService exerciseActionService;
    /**
     * 用户注册
     *
     * @param user 用户信息
     * @return 是否注册成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean register(UserPO user) {
        if (user.getUsername() == null || user.getPhone() == null) {
            throw new IllegalArgumentException("用户名和手机号不能为空");
        }

        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }

        if (!isPasswordStrong(user.getPassword())) {
            throw new IllegalArgumentException("密码强度不足，必须包含字母和数字");
        }

        UserPO existingUser = baseMapper.findByUsername(user.getUsername());
        if (existingUser != null) {
            throw new IllegalArgumentException("用户名已存在");
        }

        existingUser = baseMapper.findByPhone(user.getPhone());
        if (existingUser != null) {
            throw new IllegalArgumentException("手机号已被注册");
        }

        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            existingUser = baseMapper.findByEmail(user.getEmail());
            if (existingUser != null) {
                throw new IllegalArgumentException("邮箱已被注册");
            }
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(RoleEnum.USER);
        user.setStatus(StatusEnum.NORMAL);
        user.setGrade(GradeEnum.BEGINNER);
        user.setRegisterTime(LocalDateTime.now());
        user.setIsDeleted(false);

        return save(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addAdmin(UserPO user) {
        if (user.getUsername() == null || user.getPhone() == null) {
            throw new IllegalArgumentException("用户名和手机号不能为空");
        }

        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }

        if (!isPasswordStrong(user.getPassword())) {
            throw new IllegalArgumentException("密码强度不足，必须包含字母和数字");
        }

        UserPO existingUser = baseMapper.findByUsername(user.getUsername());
        if (existingUser != null) {
            throw new IllegalArgumentException("用户名已存在");
        }

        existingUser = baseMapper.findByPhone(user.getPhone());
        if (existingUser != null) {
            throw new IllegalArgumentException("手机号已被注册");
        }

        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            existingUser = baseMapper.findByEmail(user.getEmail());
            if (existingUser != null) {
                throw new IllegalArgumentException("邮箱已被注册");
            }
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(RoleEnum.ADMIN);
        user.setStatus(StatusEnum.NORMAL);
        user.setGrade(GradeEnum.BEGINNER);
        user.setRegisterTime(LocalDateTime.now());
        user.setIsDeleted(false);

        return save(user);
    }
    /**
     * 验证密码强度（必须包含字母和数字）
     */
    @Override
    public UserPO findByUsername(String username) {
        return baseMapper.findByUsername(username);
    }

    @Override
    public UserPO findByPhone(String phone) {
        return baseMapper.findByPhone(phone);
    }
    @Override
    public UserPO findByEmail(String email) {
        return baseMapper.findByEmail(email);
    }
    /**
     * 验证密码强度（必须包含字母和数字）
     */
    private boolean isPasswordStrong(String password) {
        if (password.length() < 6) {
            return false;
        }
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        return hasLetter && hasDigit;
    }
    /**
     * 用户登录
     *
     * @param usernameOrPhone 用户名或手机号
     * @param password 密码
     * @return 登录成功的用户信息（包含 token）
     */
    @Override
    public UserPO login(String usernameOrPhone, String password) {
        if (usernameOrPhone == null || usernameOrPhone.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名或手机号不能为空");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }

        UserPO user;
        if (usernameOrPhone.matches("^1[3-9]\\d{9}$")) {
            user = baseMapper.findByPhone(usernameOrPhone);
        } else {
            user = baseMapper.findByUsername(usernameOrPhone);
        }

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        if (user.getStatus() != StatusEnum.NORMAL) {
            throw new IllegalArgumentException("账号状态异常，无法登录");
        }
        // 生成新的 JWT 密钥（使之前的所有 token 失效）
        String newJwtSecret = UUID.randomUUID().toString().replace("-", "");
        user.setJwtSecret(newJwtSecret);
        user.setLoginTime(LocalDateTime.now());
        updateById(user);

        log.info("用户 {} 登录，JWT 密钥已更新", usernameOrPhone);

        return user;
    }

    /**
     * 根据用户 ID 获取用户信息
     *
     * @param userId 用户 ID
     * @return 用户信息
     */
    @Override
    public UserPO getUserById(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户 ID 不能为空");
        }
        UserPO user = getById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return user;
    }
    /**
     * 更新用户信息
     *
     * @param userId 用户 ID
     * @param user 用户信息
     * @return 是否更新成功
     */
// ... existing code ...
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUserInfo(Long userId, UserPO user) {
        if (userId == null) {
            throw new IllegalArgumentException("用户 ID 不能为空");
        }

        UserPO existingUser = getById(userId);
        if (existingUser == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        log.info("=== 开始更新用户信息 ===");
        log.info("userId: {}", userId);
        log.info("传入的 fitnessGoal: '{}'", user.getFitnessGoal());
        log.info("数据库中当前的 fitnessGoal: '{}'", existingUser.getFitnessGoal());
        log.info("传入的 age: {}", user.getAge());
        log.info("传入的 gender: {}", user.getGender());
        log.info("传入的 phone: {}", user.getPhone());

        if (user.getPhone() != null) {
            UserPO phoneUser = baseMapper.findByPhone(user.getPhone());
            if (phoneUser != null && !phoneUser.getUserId().equals(userId)) {
                throw new IllegalArgumentException("手机号已被其他用户注册");
            }
        }

        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            UserPO emailUser = baseMapper.findByEmail(user.getEmail());
            if (emailUser != null && !emailUser.getUserId().equals(userId)) {
                throw new IllegalArgumentException("邮箱已被其他用户注册");
            }
        }

        String fitnessGoalValue = user.getFitnessGoal() != null ? user.getFitnessGoal() : existingUser.getFitnessGoal();
        log.info("最终要更新的 fitness_goal 值：'{}'", fitnessGoalValue);

        UpdateWrapper<UserPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("user_id", userId);

        updateWrapper.set("age", user.getAge() != null ? user.getAge() : existingUser.getAge());
        updateWrapper.set("birthday", user.getBirthday() != null ? user.getBirthday() : existingUser.getBirthday());
        updateWrapper.set("gender", user.getGender() != null ? user.getGender() : existingUser.getGender());
        updateWrapper.set("phone", user.getPhone() != null ? user.getPhone() : existingUser.getPhone());
        updateWrapper.set("height", user.getHeight() != null ? user.getHeight() : existingUser.getHeight());
        updateWrapper.set("weight", user.getWeight() != null ? user.getWeight() : existingUser.getWeight());
        updateWrapper.set("fitness_goal", fitnessGoalValue);
        updateWrapper.set("grade", user.getGrade() != null ? user.getGrade() : existingUser.getGrade());
        updateWrapper.set("email", user.getEmail() != null ? user.getEmail() : existingUser.getEmail());

        log.info("生成的更新条件：userId = {}", userId);
        log.info("生成的更新字段：age={}, birthday={}, gender={}, phone={}, height={}, weight={}, fitness_goal={}, grade={}, email={}",
                user.getAge() != null ? user.getAge() : existingUser.getAge(),
                user.getBirthday() != null ? user.getBirthday() : existingUser.getBirthday(),
                user.getGender() != null ? user.getGender() : existingUser.getGender(),
                user.getPhone() != null ? user.getPhone() : existingUser.getPhone(),
                user.getHeight() != null ? user.getHeight() : existingUser.getHeight(),
                user.getWeight() != null ? user.getWeight() : existingUser.getWeight(),
                fitnessGoalValue,
                user.getGrade() != null ? user.getGrade() : existingUser.getGrade(),
                user.getEmail() != null ? user.getEmail() : existingUser.getEmail()
        );

        int rows = baseMapper.update(null, updateWrapper);
        log.info("更新 SQL 执行结果：影响行数 = {}", rows);

        UserPO updatedUser = getById(userId);
        log.info("更新后数据库中的 fitnessGoal: '{}'", updatedUser.getFitnessGoal());

        return rows > 0;
    }
    /**
     * 重置用户密码
     *
     * @param userId 用户 ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否重置成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resetPassword(Long userId, String oldPassword, String newPassword) {
        if (userId == null) {
            throw new IllegalArgumentException("用户 ID 不能为空");
        }

        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("旧密码不能为空");
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("新密码不能为空");
        }

        UserPO user = getById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        if (!isPasswordStrong(newPassword)) {
            throw new IllegalArgumentException("新密码强度不足，必须包含字母和数字");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("旧密码错误");
        }

        String encodedNewPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedNewPassword);

        boolean success = updateById(user);

        if (success) {
            log.info("用户 {} 成功重置密码", userId);
        } else {
            log.error("用户 {} 重置密码失败", userId);
        }

        return success;
    }

    /**
     * 忘记密码（无需登录，通过账号找回密码）
     *
     * @param account 账号（手机号/用户名）
     * @param newPassword 新密码
     * @return 是否重置成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean forgotPassword(String account, String newPassword) {
        if (account == null || account.trim().isEmpty()) {
            throw new IllegalArgumentException("账号不能为空");
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("新密码不能为空");
        }

        if (!isPasswordStrong(newPassword)) {
            throw new IllegalArgumentException("新密码强度不足，必须包含字母和数字");
        }

        // 根据账号类型查询用户
        UserPO user;
        if (account.matches("^1[3-9]\\d{9}$")) {
            user = baseMapper.findByPhone(account);
        } else {
            user = baseMapper.findByUsername(account);
        }

        if (user == null) {
            throw new IllegalArgumentException("账号不存在");
        }

        // 加密新密码
        String encodedNewPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedNewPassword);

        // 生成新的 JWT 密钥（使之前所有 token 失效）
        String newJwtSecret = UUID.randomUUID().toString().replace("-", "");
        user.setJwtSecret(newJwtSecret);

        boolean success = updateById(user);

        if (success) {
            log.info("用户 {} 成功找回密码，JWT 密钥已更新", account);
        } else {
            log.error("用户 {} 找回密码失败", account);
        }

        return success;
    }
    /**
     * 刷新 JWT 令牌
     *
     * @param token 旧的 JWT 令牌
     * @return 新的登录响应（包含新 token）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserLoginResponse refreshToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Token 不能为空");
        }

        String username;
        try {
            username = jwtUtil.getUsernameFromTokenWithoutValidation(token);
        } catch (Exception e) {
            throw new IllegalArgumentException("Token 格式无效");
        }

        UserPO user = baseMapper.findByUsername(username);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        boolean isValid = jwtUtil.validateToken(token, user.getJwtSecret());
        if (!isValid) {
            throw new IllegalArgumentException("Token 已过期或无效");
        }

        String newJwtSecret = UUID.randomUUID().toString().replace("-", "");

        UserPO updateEntity = new UserPO();
        updateEntity.setUserId(user.getUserId());
        updateEntity.setJwtSecret(newJwtSecret);

        int rows = baseMapper.updateById(updateEntity);

        if (rows == 0) {
            log.warn("用户 {} 刷新 Token 失败，乐观锁冲突（版本号：{}）", username, user.getVersion());
            throw new RuntimeException("刷新 Token 失败，可能因为并发操作，请重试");
        }

        String newToken = jwtUtil.createToken(username, newJwtSecret);
        Date expirationDate = jwtUtil.getExpirationDateFromToken(newToken, newJwtSecret);
        LocalDateTime expirationTime = LocalDateTime.ofInstant(
                expirationDate.toInstant(),
                java.time.ZoneId.systemDefault()
        );

        log.info("用户 {} 刷新 Token，JWT 密钥已更新", username);

        return UserLoginResponse.builder()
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
                .token(newToken)
                .tokenType("Bearer")
                .expirationTime(expirationTime)
                .build();
    }

    /**
     * 分页查询用户列表
     *
     * @param request 分页查询参数
     * @return 分页结果
     */
    // ... existing code ...

    @Override
    public Page<UserPO> pageUsers(UserPageRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("请求参数不能为空");
        }
        Integer current = request.getCurrent();
        if (current == null) {
            current = 1;
        }

        Integer pageSize = request.getPageSize();
        if (pageSize == null) {
            pageSize = 10;
        }

        Page<UserPO> page = new Page<>(current, pageSize);
        QueryWrapper<UserPO> queryWrapper = new QueryWrapper<>();

        if (request.getUsername() != null && !request.getUsername().trim().isEmpty()) {
            queryWrapper.like("username", request.getUsername());
        }

        if (request.getPhone() != null && !request.getPhone().trim().isEmpty()) {
            queryWrapper.like("phone", request.getPhone());
        }

        if (request.getRole() != null && !request.getRole().trim().isEmpty()) {
            String role = request.getRole().toLowerCase();
            if (!"user".equals(role) && !"admin".equals(role)) {
                throw new IllegalArgumentException("无效的角色参数，仅允许 user 或 admin");
            }
            queryWrapper.eq("role", role.toUpperCase());
        }

        if (request.getGender() != null && !request.getGender().trim().isEmpty()) {
            String gender = request.getGender();
            String dbGender;

            // 支持枚举名（MALE/FEMALE/UNKNOWN）和中文（男/女/未知）两种格式
            if ("MALE".equals(gender) || "男".equals(gender)) {
                dbGender = "男";
            } else if ("FEMALE".equals(gender) || "女".equals(gender)) {
                dbGender = "女";
            } else if ("UNKNOWN".equals(gender) || "未知".equals(gender)) {
                dbGender = "未知";
            } else {
                throw new IllegalArgumentException("无效的性别参数，仅允许 MALE/男、FEMALE/女 或 UNKNOWN/未知");
            }
            queryWrapper.eq("gender", dbGender);
        }

        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            String status = request.getStatus();
            if ("NORMAL".equals(status) || "正常".equals(status)) {
                status = "正常";
            } else if ("LOCKED".equals(status) || "锁定".equals(status)) {
                status = "锁定";
            } else if ("DISABLED".equals(status) || "禁用".equals(status)) {
                status = "禁用";
            } else {
                throw new IllegalArgumentException("无效的状态参数，仅允许 NORMAL/正常、LOCKED/锁定 或 DISABLED/禁用");
            }
            queryWrapper.eq("status", status);
        }

        queryWrapper.eq("is_deleted", false);

        queryWrapper.orderByDesc("register_time");

        return baseMapper.selectPage(page, queryWrapper);
    }

    // ... existing code ...

    /**
     * 查询用户的健身计划列表（按 planOrder 排序）
     */
    @Override
    public List<FitnessPlanSummaryResponse> getUserFitnessPlans(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户 ID 不能为空");
        }

        // 查询用户的健身计划，按 planOrder 升序排列
        QueryWrapper<FitnessPlanPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .eq("is_deleted", 0)
                .orderByAsc("plan_order");

        List<FitnessPlanPO> plans = fitnessPlanService.list(queryWrapper);

        // 转换为响应 DTO
        return plans.stream()
                .map(plan -> {
                    FitnessPlanSummaryResponse response = new FitnessPlanSummaryResponse();
                    response.setPlanId(plan.getPlanId());
                    response.setPlanOrder(plan.getPlanOrder());
                    response.setPlanType(plan.getPlanType());
                    response.setStatus(plan.getStatus());
                    response.setStartTime(plan.getStartTime());
                    response.setEndTime(plan.getEndTime());
                    response.setCreateTime(plan.getCreateTime());

                    // 解析 exercise_action_ids 字符串为 Long 列表（添加 null 检查）
                    if (plan.getExerciseActionIds() != null && !plan.getExerciseActionIds().trim().isEmpty()) {
                        List<Long> actionIds = Arrays.stream(plan.getExerciseActionIds().split(","))
                                .map(String::trim)
                                .filter(s -> !s.isEmpty() && !"null".equals(s))
                                .map(Long::valueOf)
                                .collect(Collectors.toList());
                        response.setExerciseActionIds(actionIds);

                    // 解析 exercise_action_reps 字符串为 Integer 列表（新增）
                        List<Integer> repsList;
                        if (plan.getExerciseActionReps() != null && !plan.getExerciseActionReps().trim().isEmpty()) {
                            repsList = Arrays.stream(plan.getExerciseActionReps().split(","))
                                    .map(String::trim)
                                    .filter(s -> !s.isEmpty() && !"null".equals(s))
                                    .map(Integer::valueOf)
                                    .collect(Collectors.toList());
                        } else {
                            repsList = new ArrayList<>();
                        }

                        response.setExerciseActionReps(repsList);

                        List<FitnessPlanSummaryResponse.ExerciseActionWithReps> actionsWithReps = new ArrayList<>();
                        for (int i = 0; i < actionIds.size(); i++) {
                            try {
                                Long actionId = actionIds.get(i);
                                ExerciseActionPO actionPO = exerciseActionService.getById(actionId);
                                if (actionPO != null) {
                                    ExerciseActionDetailResponse actionDetail = new ExerciseActionDetailResponse();
                                    BeanUtils.copyProperties(actionPO, actionDetail);

                                    Integer reps = (i < repsList.size()) ? repsList.get(i) : 0;

                                    FitnessPlanSummaryResponse.ExerciseActionWithReps actionWithReps =
                                            new FitnessPlanSummaryResponse.ExerciseActionWithReps(actionDetail, reps);
                                    actionsWithReps.add(actionWithReps);
                                }
                            } catch (Exception e) {
                                log.warn("查询锻炼动作详情失败，actionId: {}", actionIds.get(i), e);
                            }
                        }
                        response.setExerciseActionsWithReps(actionsWithReps);
                    } else {
                        response.setExerciseActionIds(new ArrayList<>());
                        response.setExerciseActionReps(new ArrayList<>());
                        response.setExerciseActionsWithReps(new ArrayList<>());
                    }

                    // 解析 diet_plan_ids 字符串为 Long 列表（添加 null 检查）
                    if (plan.getDietPlanIds() != null && !plan.getDietPlanIds().trim().isEmpty()) {
                        List<Long> dietIds = Arrays.stream(plan.getDietPlanIds().split(","))
                                .map(String::trim)
                                .filter(s -> !s.isEmpty() && !"null".equals(s))
                                .map(Long::valueOf)
                                .collect(Collectors.toList());
                        response.setDietPlanIds(dietIds);

                        List<DietPlanDetailResponse> dietPlans = new ArrayList<>();
                        for (Long dietId : dietIds) {
                            try {
                                DietPlanPO dietPlan = dietPlanService.getById(dietId);
                                if (dietPlan != null) {
                                    DietPlanDetailResponse dietPlanResponse = new DietPlanDetailResponse();
                                    BeanUtils.copyProperties(dietPlan, dietPlanResponse);
                                    dietPlans.add(dietPlanResponse);
                                }
                            } catch (Exception e) {
                                log.warn("查询饮食计划详情失败，dietId: {}", dietId, e);
                            }
                        }
                        response.setDietPlans(dietPlans);
                    } else {
                        response.setDietPlanIds(new ArrayList<>());
                        response.setDietPlans(new ArrayList<>());
                    }

                    return response;
                })
                .collect(Collectors.toList());
    }
    @Override
    public AdminUserDetailResponse getUserDetail(Long userId) {
        // 1. 查询用户
        UserPO user = this.getById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        // 2. 转换为响应 DTO
        // 2. 转换为响应 DTO
        return AdminUserDetailResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .phone(user.getPhone())
                .email(user.getEmail())
                .gender(user.getGender() != null ? user.getGender().name() : null)
                .age(user.getAge())
                .birthday(user.getBirthday() != null ? user.getBirthday().toString() : null)
                .height(user.getHeight())
                .weight(user.getWeight())
                .grade(user.getGrade() != null ? user.getGrade().name() : null)
                .fitnessGoal(user.getFitnessGoal())
                .role(user.getRole() != null ? user.getRole().name() : null)
                .registerTime(user.getRegisterTime())
                .loginTime(user.getLoginTime())
                .createTime(user.getRegisterTime())
                .updateTime(user.getLoginTime())
                .build();
    }

}
