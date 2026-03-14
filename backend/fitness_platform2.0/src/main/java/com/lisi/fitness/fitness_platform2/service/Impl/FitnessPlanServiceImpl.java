package com.lisi.fitness.fitness_platform2.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lisi.fitness.fitness_platform2.constant.enums.GenderEnum;
import com.lisi.fitness.fitness_platform2.constant.enums.GradeEnum;
import com.lisi.fitness.fitness_platform2.constant.enums.PlanStatusEnum;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.AdminFitnessPlanPageRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.FitnessPlanGenerateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.FitnessPlanListRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.FitnessPlanUpdateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.*;
import com.lisi.fitness.fitness_platform2.entity.PO.DietPlanPO;
import com.lisi.fitness.fitness_platform2.entity.PO.ExerciseActionPO;
import com.lisi.fitness.fitness_platform2.entity.PO.FitnessPlanPO;
import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;
import com.lisi.fitness.fitness_platform2.mapper.FitnessPlanMapper;
import com.lisi.fitness.fitness_platform2.service.DietPlanService;
import com.lisi.fitness.fitness_platform2.service.ExerciseActionService;
import com.lisi.fitness.fitness_platform2.service.FitnessPlanService;
import com.lisi.fitness.fitness_platform2.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
// Deleted:import sun.plugin.util.UserProfile;
// Deleted:import static net.sf.jsqlparser.util.validation.metadata.NamedObject.user;
/**
 * 健身计划业务逻辑实现类
 */
@Slf4j
@Service
public class FitnessPlanServiceImpl extends ServiceImpl<FitnessPlanMapper, FitnessPlanPO> implements FitnessPlanService {

    @Autowired
    @Lazy
    private UserService userService;

    @Autowired
    private ExerciseActionService exerciseActionService;

    @Autowired
    private DietPlanService dietPlanService;

    /**
     * 根据用户信息自动生成健身计划
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FitnessPlanGenerateResponse autoGeneratePlan(Long userId, FitnessPlanGenerateRequest request) {
        log.info("=== 开始为用户 {} 自动生成健身计划 ===", userId);

        // 1. 获取用户信息
        UserPO user = userService.getById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        log.info("用户信息：username={}, age={}, gender={}, height={}, weight={}, fitnessGoal={}, grade={}",
                user.getUsername(), user.getAge(), user.getGender(),
                user.getHeight(), user.getWeight(), user.getFitnessGoal(), user.getGrade());

        // 2. 计算用户画像数据
        UserProfile profile = calculateUserProfile(user);
        log.info("用户画像：BMR={}, TDEE={}, 目标热量={}", profile.getBmr(), profile.getTdee(), profile.getTargetCalories());

        // 3. 生成训练计划
        TrainingPlan trainingPlan = generateTrainingPlan(user, request, profile);
        log.info("训练计划：动作数量={}, 动作 IDs={}",
                trainingPlan.getExerciseActions().size(), trainingPlan.getExerciseActionIds());

        // 4. 生成饮食计划
        List<DietPlanPO> dietPlans = generateDietPlans(user, profile, request.getPlanType());
        log.info("饮食计划：生成数量={}", dietPlans.size());

        // 5. 持久化健身计划
        FitnessPlanPO fitnessPlan = saveFitnessPlan(userId, user, request, trainingPlan, dietPlans);
        log.info("健身计划已保存：planId={}, planOrder={}", fitnessPlan.getPlanId(), fitnessPlan.getPlanOrder());

        // 6. 持久化饮食计划
        List<DietPlanDetailResponse> dietPlanResponses = saveDietPlans(dietPlans, userId, fitnessPlan.getPlanId());

        // 7. 构建响应
        FitnessPlanGenerateResponse response = buildResponse(fitnessPlan, trainingPlan, dietPlans, profile, dietPlanResponses);

        log.info("健身计划生成成功：planId={}, 动作数={}, 饮食方案数={}",
                fitnessPlan.getPlanId(), trainingPlan.getExerciseActions().size(), dietPlans.size());

        return response;
    }

    /**
     * 计算用户画像
     */
    private UserProfile calculateUserProfile(UserPO user) {
        UserProfile profile = new UserProfile();

        // 1. 计算 BMR（基础代谢率）
        double bmr;
        if (user.getGender() == GenderEnum.MALE) {
            bmr = 88.362 + (13.397 * user.getWeight()) + (4.799 * user.getHeight() * 100) - (5.677 * user.getAge());
        } else {
            bmr = 447.593 + (9.247 * user.getWeight()) + (3.098 * user.getHeight() * 100) - (4.330 * user.getAge());
        }
        profile.setBmr(bmr);

        // 2. 根据健身等级计算 TDEE（每日总消耗）
        double activityFactor;
        switch (user.getGrade()) {
            case INTERMEDIATE:
                activityFactor = 1.55;
                break;
            case ADVANCED:
                activityFactor = 1.725;
                break;
            case EXPERT:
                activityFactor = 1.9;
                break;
            default: // BEGINNER
                activityFactor = 1.375;
        }
        profile.setTdee(bmr * activityFactor);

        // 3. 根据健身目标调整热量
        double targetCalories;
        String goal = user.getFitnessGoal();
        if (goal != null && goal.contains("增肌")) {
            targetCalories = profile.getTdee() + 400;
        } else if (goal != null && goal.contains("减脂")) {
            targetCalories = profile.getTdee() - 400;
        } else {
            targetCalories = profile.getTdee();
        }
        profile.setTargetCalories((int) Math.round(targetCalories));

        return profile;
    }

    /**
     * 生成训练计划
     */
    private TrainingPlan generateTrainingPlan(UserPO user, FitnessPlanGenerateRequest request, UserProfile profile) {
        TrainingPlan plan = new TrainingPlan();

        // 1. 确定训练频率
        int trainingDays;
        if (request.getTrainingDaysPerWeek() != null) {
            trainingDays = Math.min(Math.max(request.getTrainingDaysPerWeek(), 3), 6);
        } else {
            switch (user.getGrade()) {
                case INTERMEDIATE:
                    trainingDays = 4;
                    break;
                case ADVANCED:
                case EXPERT:
                    trainingDays = 5;
                    break;
                default:
                    trainingDays = 3;
            }
        }
        plan.setTrainingDaysPerWeek(trainingDays);

        // 2. 筛选合适的动作
        QueryWrapper<ExerciseActionPO> queryWrapper = new QueryWrapper<>();

        // 难度匹配
        Integer difficulty;
        switch (user.getGrade()) {
            case INTERMEDIATE:
                difficulty = 2;
                break;
            case ADVANCED:
                difficulty = 3;
                break;
            case EXPERT:
                difficulty = 4;
                break;
            default:
                difficulty = 1;
        }
        queryWrapper.eq("difficulty", difficulty);

        // 器械偏好筛选
        if (request.getPreferredEquipment() != null && !request.getPreferredEquipment().isEmpty()) {
            queryWrapper.and(qw -> qw.eq("equipment", request.getPreferredEquipment())
                    .or().eq("equipment", "无器械"));
        }

        // 肌群偏好筛选
        if (request.getPreferredMuscle() != null && !request.getPreferredMuscle().isEmpty()) {
            queryWrapper.eq("target_muscle", request.getPreferredMuscle());
        }

        // 状态筛选（只选启用的动作）
        queryWrapper.eq("status", 1);

        List<ExerciseActionPO> actions = exerciseActionService.list(queryWrapper);

        // 如果没有筛选到动作，使用默认动作
        if (actions.isEmpty()) {
            // 使用分页查询替代 last("LIMIT 10")，避免 SQL 注入风险
            Page<ExerciseActionPO> page = new Page<>(1, 10);
            QueryWrapper<ExerciseActionPO> defaultQueryWrapper = new QueryWrapper<>();
            defaultQueryWrapper.eq("status", 1)
                    .orderByAsc("action_id");

            IPage<ExerciseActionPO> resultPage = exerciseActionService.page(page, defaultQueryWrapper);
            actions = resultPage.getRecords();
        }

        // 3. 限制动作数量（每个训练日 5-8 个动作）
        int maxActions = trainingDays * 6;
        if (actions.size() > maxActions) {
            actions = actions.subList(0, maxActions);
        }

        plan.setExerciseActions(actions);
        plan.setExerciseActionIds(actions.stream()
                .map(ExerciseActionPO::getActionId)
                .map(String::valueOf)
                .collect(Collectors.joining(",")));

        // 4. 为每个动作生成推荐次数（新增）
        List<Integer> repsList = generateActionReps(actions, user, profile);
        plan.setExerciseActionReps(repsList.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",")));

        return plan;
    }

    /**
     * 为健身动作生成推荐次数
     * 根据用户等级、健身目标和动作类型智能分配次数
     */
    private List<Integer> generateActionReps(List<ExerciseActionPO> actions, UserPO user, UserProfile profile) {
        List<Integer> repsList = new ArrayList<>();

        // 根据健身目标确定次数范围
        int minReps, maxReps;
        String goal = user.getFitnessGoal();

        if (goal != null && goal.contains("增肌")) {
            // 增肌：8-12 次（肌肥大区间）
            minReps = 8;
            maxReps = 12;
        } else if (goal != null && goal.contains("减脂")) {
            // 减脂：12-20 次（耐力区间）
            minReps = 12;
            maxReps = 20;
        } else {
            // 维持/力量：4-8 次（力量区间）
            minReps = 4;
            maxReps = 8;
        }

        // 根据等级微调
        int levelAdjustment = 0;
        switch (user.getGrade()) {
            case BEGINNER:
                levelAdjustment = -2;  // 新手减少次数
                break;
            case INTERMEDIATE:
                levelAdjustment = 0;
                break;
            case ADVANCED:
                levelAdjustment = 2;
                break;
            case EXPERT:
                levelAdjustment = 4;
                break;
        }

        // 为每个动作生成次数
        Random random = new Random();
        for (ExerciseActionPO action : actions) {
            // 基础次数在范围内随机
            int baseReps = minReps + random.nextInt(maxReps - minReps + 1);

            // 根据难度调整：难度越高，次数适当减少
            int difficultyAdjustment = 0;
            if (action.getDifficulty() != null) {
                switch (action.getDifficulty()) {
                    case 1:  // 简单
                        difficultyAdjustment = 2;
                        break;
                    case 2:  // 中等
                        difficultyAdjustment = 0;
                        break;
                    case 3:  // 困难
                        difficultyAdjustment = -2;
                        break;
                    case 4:  // 专家
                        difficultyAdjustment = -4;
                        break;
                }
            }

            // 计算最终次数（至少 3 次，最多 25 次）
            int finalReps = baseReps + levelAdjustment + difficultyAdjustment;
            finalReps = Math.max(3, Math.min(25, finalReps));

            repsList.add(finalReps);
        }

        return repsList;
    }
    /**
     * 生成饮食计划
     */
    private List<DietPlanPO> generateDietPlans(UserPO user, UserProfile profile, String planType) {
        List<DietPlanPO> dietPlans = new ArrayList<>();

        // 1. 计算宏量营养素分配
        int targetCalories = profile.getTargetCalories();
        double proteinGrams, fatGrams, carbGrams;

        String goal = user.getFitnessGoal();
        if (goal != null && goal.contains("增肌")) {
            proteinGrams = 2.0 * user.getWeight();
            fatGrams = 0.9 * user.getWeight();
            carbGrams = (targetCalories - (proteinGrams * 4 + fatGrams * 9)) / 4;
        } else if (goal != null && goal.contains("减脂")) {
            proteinGrams = 1.8 * user.getWeight();
            fatGrams = 0.7 * user.getWeight();
            carbGrams = (targetCalories - (proteinGrams * 4 + fatGrams * 9)) / 4;
        } else {
            proteinGrams = 1.6 * user.getWeight();
            fatGrams = 0.8 * user.getWeight();
            carbGrams = (targetCalories - (proteinGrams * 4 + fatGrams * 9)) / 4;
        }

        // 2. 分配三餐 + 加餐的热量
        double breakfastCalories = targetCalories * 0.25;
        double lunchCalories = targetCalories * 0.35;
        double dinnerCalories = targetCalories * 0.25;
        double snackCalories = targetCalories * 0.15;

        // 3. 查询饮食方案
        String[] mealTypes = {"早餐", "午餐", "晚餐", "加餐"};
        double[] mealCalories = {breakfastCalories, lunchCalories, dinnerCalories, snackCalories};

        for (int i = 0; i < mealTypes.length; i++) {
            String mealType = mealTypes[i];
            double targetMealCalories = mealCalories[i];

            // 查询符合热量范围的饮食方案（±50kcal 误差）
            QueryWrapper<DietPlanPO> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("meal_type", mealType)
                    .between("calorie_kcal",
                            BigDecimal.valueOf(targetMealCalories - 50),
                            BigDecimal.valueOf(targetMealCalories + 50))
                    .orderByAsc("diet_id");

            // 使用分页查询替代 last("LIMIT 1")，避免 SQL 注入风险
            Page<DietPlanPO> page = new Page<>(1, 1);
            IPage<DietPlanPO> resultPage = dietPlanService.page(page, queryWrapper);

            List<DietPlanPO> plans = resultPage.getRecords();
            if (!plans.isEmpty()) {
                // 关键修复：复制一份，清除 dietId，避免主键冲突
                DietPlanPO template = plans.get(0);
                DietPlanPO newPlan = new DietPlanPO();
                // 显式设置业务字段
                newPlan.setDietName(template.getDietName());
                newPlan.setMaterials(template.getMaterials());
                newPlan.setCalorieKcal(template.getCalorieKcal());
                newPlan.setMealType(template.getMealType());
                newPlan.setIsDeleted(0);
                // 不设置 dietId，让数据库自动生成
                log.info("复制饮食计划模板：dietId={}, dietName={}, mealType={}",
                        template.getDietId(), template.getDietName(), template.getMealType());

                dietPlans.add(newPlan);
            } else {
                // 如果没有匹配的，创建一个默认方案
                DietPlanPO defaultPlan = createDefaultDietPlan(mealType, targetMealCalories);
                dietPlans.add(defaultPlan);
            }
        }

        return dietPlans;
    }

    /**
     * 创建默认饮食计划
     */
    private DietPlanPO createDefaultDietPlan(String mealType, double calories) {
        DietPlanPO plan = new DietPlanPO();
        plan.setMealType(mealType);
        plan.setDietName(mealType + " - 均衡营养");
        plan.setCalorieKcal(BigDecimal.valueOf(calories).setScale(2, BigDecimal.ROUND_HALF_UP));

        String materials;
        switch (mealType) {
            case "早餐":
                materials = "燕麦片 50g, 鸡蛋 2 个，牛奶 250ml, 水果 1 份";
                break;
            case "午餐":
                materials = "鸡胸肉 150g, 米饭 200g, 蔬菜 200g, 橄榄油 10g";
                break;
            case "晚餐":
                materials = "鱼肉 150g, 红薯 150g, 西兰花 200g";
                break;
            default:
                materials = "坚果 30g, 酸奶 100g";
        }
        plan.setMaterials(materials);
        plan.setIsDeleted(0);

        return plan;
    }

    /**
     * 保存健身计划
     */
    private FitnessPlanPO saveFitnessPlan(Long userId, UserPO user, FitnessPlanGenerateRequest request, TrainingPlan trainingPlan, List<DietPlanPO> dietPlans) {
        // 获取用户下一个计划顺序号
        // 注意：高并发场景下可能存在 planOrder 重复风险
        // 改进方案：添加数据库唯一索引 + 重试机制，或使用 Redis 原子递增
        QueryWrapper<FitnessPlanPO> countQuery = new QueryWrapper<>();
        countQuery.eq("user_id", userId)
                .eq("is_deleted", 0);
        Long count = baseMapper.selectCount(countQuery);
        int planOrder = count.intValue() + 1;

        // 根据用户等级确定周期和难度
        Integer duration;
        Integer difficulty;

        // 根据用户等级设置周期和难度
        switch (user.getGrade()) {
            case BEGINNER:
                duration = 4;  // 新手 4 周
                difficulty = 1; // 初级
                break;
            case INTERMEDIATE:
                duration = 8;  // 中级 8 周
                difficulty = 2; // 中级
                break;
            case ADVANCED:
                duration = 12; // 高级 12 周
                difficulty = 3; // 高级
                break;
            case EXPERT:
                duration = 16; // 专家 16 周
                difficulty = 3; // 高级
                break;
            default:
                duration = 4;
                difficulty = 1;
        }

        // 自动生成计划名称
        String planName = generatePlanName(request.getPlanType(), planOrder);
        log.info("自动生成的计划名称：{}", planName);

        // 先创建健身计划（不设置 dietPlanIds）
        FitnessPlanPO fitnessPlan = new FitnessPlanPO();
        fitnessPlan.setUserId(userId);
        fitnessPlan.setPlanOrder(planOrder);
        fitnessPlan.setPlanName(planName);  // 新增：设置计划名称
        fitnessPlan.setPlanType(request.getPlanType());
        fitnessPlan.setStartTime(request.getStartTime() != null ? request.getStartTime() : LocalDateTime.now());
        fitnessPlan.setEndTime(request.getEndTime() != null ? request.getEndTime() : LocalDateTime.now().plusDays(30));
        fitnessPlan.setStatus(PlanStatusEnum.ON_GOING);
        fitnessPlan.setCheckInTimes(0);
        fitnessPlan.setExerciseActionIds(trainingPlan.getExerciseActionIds());
        fitnessPlan.setExerciseActionReps(trainingPlan.getExerciseActionReps());  // 新增：设置动作次数
        fitnessPlan.setDuration(duration);  // 设置周期
        fitnessPlan.setDifficulty(difficulty);  // 设置难度
        fitnessPlan.setCreator("algorithm");
        fitnessPlan.setIsDeleted(0);

        // 插入健身计划，生成 planId
        baseMapper.insert(fitnessPlan);
        log.info("健身计划已插入：planId={}", fitnessPlan.getPlanId());

        // 现在有了 fitnessPlanId，保存饮食计划并收集 dietId
        List<Long> dietIdList = new ArrayList<>();
        for (DietPlanPO plan : dietPlans) {
            plan.setFitnessPlanId(fitnessPlan.getPlanId());
            plan.setIsDeleted(0);
            dietPlanService.save(plan);

            // 收集保存后的 dietId
            log.info("保存饮食计划：dietId={}, dietName={}", plan.getDietId(), plan.getDietName());
            if (plan.getDietId() != null) {
                dietIdList.add(plan.getDietId());
            }
        }

        // 构建 dietPlanIds 字符串
        String dietPlanIds = dietIdList.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        log.info("构建 dietPlanIds 字符串：{}", dietPlanIds);

        // 更新健身计划的 dietPlanIds 字段
        fitnessPlan.setDietPlanIds(dietPlanIds);
        baseMapper.updateById(fitnessPlan);
        log.info("健身计划已更新：planId={}, dietPlanIds={}", fitnessPlan.getPlanId(), fitnessPlan.getDietPlanIds());

        return fitnessPlan;
    }
// ... existing code ...
    /**
     * 自动生成计划名称
     * 格式：{计划类型} - 第{顺序号}号
     * 例如：增肌 - 第 1 号
     */
    private String generatePlanName(String planType, int planOrder) {
        if (planType == null || planType.trim().isEmpty()) {
            planType = "健身";
        }
        // 移除计划类型中已有的"计划"字样，避免重复
        String cleanPlanType = planType.replace("计划", "").trim();
        return String.format("%s - 第%d号", cleanPlanType, planOrder);
    }

    /**
     * 保存饮食计划并返回响应 DTO 列表
     */
    private List<DietPlanDetailResponse> saveDietPlans(List<DietPlanPO> dietPlans, Long userId, Long fitnessPlanId) {
        List<DietPlanDetailResponse> responses = new ArrayList<>();

        for (DietPlanPO plan : dietPlans) {
            // 不再调用 dietPlanService.save(plan)，因为已经在 saveFitnessPlan 中保存过了

            // 构建响应对象
            DietPlanDetailResponse response = new DietPlanDetailResponse();
            response.setDietId(plan.getDietId());
            response.setDietName(plan.getDietName());
            response.setMaterials(plan.getMaterials());
            response.setCalorieKcal(plan.getCalorieKcal());
            response.setMealType(plan.getMealType());
            response.setFitnessPlanId(plan.getFitnessPlanId());
            responses.add(response);
        }

        return responses;
    }

    /**
     * 构建响应对象
     */
    private FitnessPlanGenerateResponse buildResponse(FitnessPlanPO fitnessPlan, TrainingPlan trainingPlan,
                                                      List<DietPlanPO> dietPlans, UserProfile profile,
                                                      List<DietPlanDetailResponse> dietPlanResponses) {
        return FitnessPlanGenerateResponse.builder()
                .planId(fitnessPlan.getPlanId())
                .userId(fitnessPlan.getUserId())
                .planOrder(fitnessPlan.getPlanOrder())
                .planType(fitnessPlan.getPlanType())
                .status(fitnessPlan.getStatus())
                .exerciseActionIds(trainingPlan.getExerciseActions().stream()
                        .map(ExerciseActionPO::getActionId)
                        .collect(Collectors.toList()))
                .exerciseActionReps(parseRepsString(trainingPlan.getExerciseActionReps()))  // 新增：解析次数列表
                .dietPlanIds(dietPlanResponses.stream()
                        .map(DietPlanDetailResponse::getDietId)
                        .collect(Collectors.toList()))
                .dailyCalorieIntake(profile.getTargetCalories())
                .bmr(profile.getBmr())
                .tdee(profile.getTdee())
                .startTime(fitnessPlan.getStartTime())
                .endTime(fitnessPlan.getEndTime())
                .createTime(fitnessPlan.getCreateTime())
                .dietPlans(dietPlanResponses)
                .build();
    }

    /**
     * 解析次数字符串为 Integer 列表
     */
    private List<Integer> parseRepsString(String repsString) {
        if (repsString == null || repsString.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(repsString.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Integer::valueOf)
                .collect(Collectors.toList());
    }

    /**
     * 删除健身计划（逻辑删除，状态改为已取消）
     * @param userId 当前用户 ID
     * @param planId 计划 ID
     * @return 删除结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePlan(Long userId, Long planId) {
        log.info("=== 开始删除健身计划 ===");
        log.info("userId: {}, planId: {}", userId, planId);

        // 1. 查询健身计划
        FitnessPlanPO plan = baseMapper.selectById(planId);
        if (plan == null) {
            throw new IllegalArgumentException("健身计划不存在");
        }

        log.info("查询到健身计划：planId={}, planOrder={}, userId={}, status={}",
                plan.getPlanId(), plan.getPlanOrder(), plan.getUserId(), plan.getStatus());

        // 2. 校验计划归属（用户只能删除自己的计划）
        if (!plan.getUserId().equals(userId)) {
            log.error("计划归属校验失败：当前用户 ID={}, 计划用户 ID={}", userId, plan.getUserId());
            throw new IllegalArgumentException("无权删除其他用户的健身计划");
        }

        // 3. 检查计划状态（已取消的计划不能重复删除）
        if (plan.getStatus() == PlanStatusEnum.CANCELED) {
            log.warn("计划已取消，无需重复删除：planId={}", planId);
            return true;
        }

        // 4. 逻辑删除：将状态改为已取消
        plan.setStatus(PlanStatusEnum.CANCELED);
        int updateCount = baseMapper.updateById(plan);

        log.info("健身计划逻辑删除完成：planId={}, updateCount={}, 新状态={}",
                planId, updateCount, plan.getStatus());

        return updateCount > 0;
    }

    /**
     * 查询单个健身计划详情
     */
    @Override
    public FitnessPlanDetailResponse getPlanDetail(Long currentUserId, Long planId, boolean isAdmin) {
        log.info("=== 开始查询健身计划详情，planId={}, currentUserId={}, isAdmin={} ===",
                planId, currentUserId, isAdmin);

        // 1. 查询健身计划
        FitnessPlanPO plan = getById(planId);
        if (plan == null) {
            log.error("健身计划不存在：planId={}", planId);
            throw new IllegalArgumentException("健身计划不存在");
        }

        log.info("查询到健身计划：planId={}, planOrder={}, userId={}, status={}",
                plan.getPlanId(), plan.getPlanOrder(), plan.getUserId(), plan.getStatus());

        // 2. 权限校验：非管理员只能查询自己的计划
        if (!isAdmin && !plan.getUserId().equals(currentUserId)) {
            log.error("权限校验失败：当前用户 ID={}, 计划用户 ID={}", currentUserId, plan.getUserId());
            throw new IllegalArgumentException("无权查询其他用户的健身计划");
        }

        // 3. 转换为详情响应 DTO
        FitnessPlanDetailResponse response = FitnessPlanDetailResponse.builder()
                .planId(plan.getPlanId())
                .userId(plan.getUserId())
                .planOrder(plan.getPlanOrder())
                .planName(plan.getPlanName())
                .planType(plan.getPlanType())
                .duration(plan.getDuration())
                .difficulty(plan.getDifficulty())
                .status(plan.getStatus())
                .checkInTimes(plan.getCheckInTimes())
                .creator(plan.getCreator())
                .startTime(plan.getStartTime())
                .endTime(plan.getEndTime())
                .createTime(plan.getCreateTime())
                .updateTime(plan.getUpdateTime())
                .build();

        // 4. 解析健身动作 ID 列表
        if (plan.getExerciseActionIds() != null && !plan.getExerciseActionIds().trim().isEmpty()) {
            List<Long> actionIds = Arrays.stream(plan.getExerciseActionIds().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty() && !"null".equals(s))
                    .map(Long::valueOf)
                    .collect(Collectors.toList());
            response.setExerciseActionIds(actionIds);

            // 解析健身动作重复次数
            List<Integer> repsList = new ArrayList<>();
            if (plan.getExerciseActionReps() != null && !plan.getExerciseActionReps().trim().isEmpty()) {
                repsList = Arrays.stream(plan.getExerciseActionReps().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty() && !"null".equals(s))
                        .map(Integer::valueOf)
                        .collect(Collectors.toList());
            }
            response.setExerciseActionReps(repsList);

            // 5. 查询健身动作详情并组装
            List<FitnessPlanSummaryResponse.ExerciseActionWithReps> actionsWithReps = new ArrayList<>();
            for (int i = 0; i < actionIds.size(); i++) {
                Long actionId = actionIds.get(i);
                try {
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
                    log.warn("查询锻炼动作详情失败，actionId: {}", actionId, e);
                }
            }
            response.setExerciseActionsWithReps(actionsWithReps);
        } else {
            response.setExerciseActionIds(new ArrayList<>());
            response.setExerciseActionReps(new ArrayList<>());
            response.setExerciseActionsWithReps(new ArrayList<>());
        }

        // 6. 解析饮食计划 ID 列表
        if (plan.getDietPlanIds() != null && !plan.getDietPlanIds().trim().isEmpty()) {
            List<Long> dietIds = Arrays.stream(plan.getDietPlanIds().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty() && !"null".equals(s))
                    .map(Long::valueOf)
                    .collect(Collectors.toList());
            response.setDietPlanIds(dietIds);

            // 7. 查询饮食计划详情
            List<DietPlanDetailResponse> dietPlans = new ArrayList<>();
            if (!dietIds.isEmpty()) {
                List<DietPlanPO> dietPlansPO = dietPlanService.listByIds(dietIds);
                Map<Long, DietPlanPO> dietPlanMap = dietPlansPO.stream()
                        .collect(Collectors.toMap(DietPlanPO::getDietId, po -> po));

                for (Long dietId : dietIds) {
                    DietPlanPO dietPlan = dietPlanMap.get(dietId);
                    if (dietPlan != null) {
                        DietPlanDetailResponse dietPlanResponse = new DietPlanDetailResponse();
                        BeanUtils.copyProperties(dietPlan, dietPlanResponse);
                        dietPlans.add(dietPlanResponse);
                    }
                }
            }
            response.setDietPlans(dietPlans);
        } else {
            response.setDietPlanIds(new ArrayList<>());
            response.setDietPlans(new ArrayList<>());
        }

        log.info("健身计划详情查询成功：planId={}, 动作数={}, 饮食计划数={}",
                planId,
                response.getExerciseActionsWithReps() != null ? response.getExerciseActionsWithReps().size() : 0,
                response.getDietPlans() != null ? response.getDietPlans().size() : 0);

        return response;
    }

    /**
     * 管理员分页查询所有健身计划
     * @param request 分页查询参数
     * @return 分页结果
     */
    @Override
    public Page<AdminFitnessPlanItemResponse> pageAllPlans(AdminFitnessPlanPageRequest request) {
        log.info("=== 管理员分页查询所有健身计划 ===");
        log.info("查询参数：current={}, pageSize={}, planType={}, status={}, userId={}, username={}",
                request.getCurrent(), request.getPageSize(),
                request.getPlanType(), request.getStatus(),
                request.getUserId(), request.getUsername());

        // 1. 构建分页对象
        Integer current = (request.getCurrent() == null) ? 1 : request.getCurrent();
        Integer pageSize = (request.getPageSize() == null) ? 10 : request.getPageSize();
        Page<FitnessPlanPO> page = new Page<>(current, pageSize);
        // 2. 构建动态查询条件
        QueryWrapper<FitnessPlanPO> queryWrapper = new QueryWrapper<>();

        // 计划类型精确查询
        if (request.getPlanType() != null && !request.getPlanType().trim().isEmpty()) {
            queryWrapper.eq("plan_type", request.getPlanType());
        }

        // 计划状态精确查询
        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            try {
                // 将前端传入的字符串转换为 PlanStatusEnum 枚举
                PlanStatusEnum statusEnum = PlanStatusEnum.fromValue(request.getStatus());
                queryWrapper.eq("status", statusEnum);
                log.info("状态参数转换成功：{} -> {}", request.getStatus(), statusEnum);
            } catch (IllegalArgumentException e) {
                log.warn("无效的状态参数：{}, 允许的值：ON_GOING, COMPLETED, CANCELED", request.getStatus());
                // 返回空结果，避免非法值查询
                Page<AdminFitnessPlanItemResponse> emptyPage = new Page<>(request.getCurrent(), request.getPageSize(), 0);
                return emptyPage;
            }
        }


        // 归属用户 ID 精确查询
        if (request.getUserId() != null) {
            queryWrapper.eq("user_id", request.getUserId());
        }

        // 归属用户姓名模糊查询（需要关联用户表）
        if (request.getUsername() != null && !request.getUsername().trim().isEmpty()) {
            // 使用子查询实现关联查询
            QueryWrapper<UserPO> userQuery = new QueryWrapper<>();
            userQuery.like("username", request.getUsername())
                    .eq("is_deleted", 0);

            // 获取匹配的用户 ID 列表
            List<UserPO> matchedUsers = userService.list(userQuery);
            List<Long> userIds = matchedUsers.stream()
                    .map(UserPO::getUserId)
                    .collect(Collectors.toList());

            if (userIds.isEmpty()) {
                // 如果没有匹配的用户，返回空结果
                Page<AdminFitnessPlanItemResponse> emptyPage = new Page<>(request.getCurrent(), request.getPageSize(), 0);
                return emptyPage;
            }

            queryWrapper.in("user_id", userIds);
        }

        // 只查询未删除的计划
        queryWrapper.eq("is_deleted", 0);

        // 按创建时间倒序排列
        queryWrapper.orderByDesc("create_time");

        // 3. 执行分页查询
        Page<FitnessPlanPO> poPage = this.page(page, queryWrapper);

        log.info("分页查询结果：总记录数={}, 总页数={}", poPage.getTotal(), poPage.getPages());

        // 4. 批量将 PO 转换为响应 DTO，并补充归属者姓名
        IPage<AdminFitnessPlanItemResponse> iPageResult = poPage.convert(po -> {
            AdminFitnessPlanItemResponse response = AdminFitnessPlanItemResponse.builder()
                    .planId(po.getPlanId())
                    .userId(po.getUserId())
                    .planOrder(po.getPlanOrder())
                    .planName(po.getPlanName())
                    .planType(po.getPlanType())
                    .duration(po.getDuration())
                    .difficulty(po.getDifficulty())
                    .status(po.getStatus())
                    .checkInTimes(po.getCheckInTimes())
                    .creator(po.getCreator())
                    .startTime(po.getStartTime())
                    .endTime(po.getEndTime())
                    .createTime(po.getCreateTime())
                    .updateTime(po.getUpdateTime())
                    .build();

            // 查询归属用户姓名
            try {
                UserPO user = userService.getById(po.getUserId());
                if (user != null) {
                    response.setUsername(user.getUsername());
                } else {
                    response.setUsername("未知用户");
                }
            } catch (Exception e) {
                log.warn("查询归属用户姓名失败，userId: {}", po.getUserId(), e);
                response.setUsername("未知用户");
            }

            // 5. 统计关联的健身动作数量
            if (po.getExerciseActionIds() != null && !po.getExerciseActionIds().trim().isEmpty()) {
                List<Long> actionIds = Arrays.stream(po.getExerciseActionIds().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty() && !"null".equals(s))
                        .map(Long::valueOf)
                        .collect(Collectors.toList());
                response.setExerciseActionCount(actionIds.size());
            } else {
                response.setExerciseActionCount(0);
            }

            // 6. 统计关联的饮食计划数量
            if (po.getDietPlanIds() != null && !po.getDietPlanIds().trim().isEmpty()) {
                List<Long> dietIds = Arrays.stream(po.getDietPlanIds().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty() && !"null".equals(s))
                        .map(Long::valueOf)
                        .collect(Collectors.toList());
                response.setDietPlanCount(dietIds.size());
            } else {
                response.setDietPlanCount(0);
            }
            return response;
        });

        // 7. 将 IPage 转换为 Page 返回
        Page<AdminFitnessPlanItemResponse> responsePage = new Page<>(
                iPageResult.getCurrent(),
                iPageResult.getSize(),
                iPageResult.getTotal()
        );
        responsePage.setRecords(iPageResult.getRecords());
        responsePage.setPages(iPageResult.getPages());

        log.info("管理员分页查询健身计划完成：total={}, pages={}",
                responsePage.getTotal(), responsePage.getPages());

        return responsePage;
    }
    /**
     * 用户分页查询自己的健身计划列表
     * @param userId 用户 ID
     * @param request 查询参数
     * @return 分页结果
     */
    @Override
    public Page<FitnessPlanListResponse.FitnessPlanItemResponse> pageUserPlans(Long userId, FitnessPlanListRequest request) {
        log.info("=== 用户分页查询自己的健身计划列表 ===");
        log.info("userId: {}, 查询参数：current={}, pageSize={}, planType={}, status={}",
                userId, request.getCurrent(), request.getPageSize(),
                request.getPlanType(), request.getStatus());

        if (userId == null) {
            throw new IllegalArgumentException("用户 ID 不能为空");
        }

        // 1. 构建分页对象
        Integer current = (request.getCurrent() == null) ? 1 : request.getCurrent();
        Integer pageSize = (request.getPageSize() == null) ? 10 : request.getPageSize();
        Page<FitnessPlanPO> page = new Page<>(current, pageSize);

        // 2. 构建动态查询条件
        QueryWrapper<FitnessPlanPO> queryWrapper = new QueryWrapper<>();

        // 必须匹配当前用户 ID
        queryWrapper.eq("user_id", userId);

        // 计划类型精确查询（可选）
        if (request.getPlanType() != null && !request.getPlanType().trim().isEmpty()) {
            queryWrapper.eq("plan_type", request.getPlanType());
        }

        // 计划状态精确查询（可选）
        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            try {
                PlanStatusEnum statusEnum = PlanStatusEnum.fromValue(request.getStatus());
                queryWrapper.eq("status", statusEnum);
                log.info("用户查询 - 状态参数转换成功：{} -> {}", request.getStatus(), statusEnum);
            } catch (IllegalArgumentException e) {
                log.warn("用户查询 - 无效的状态参数：{}", request.getStatus());
                // 返回空结果
                Page<FitnessPlanListResponse.FitnessPlanItemResponse> emptyPage = new Page<>(request.getCurrent(), request.getPageSize(), 0);
                return emptyPage;
            }
        }

        // 只查询未删除的计划
        queryWrapper.eq("is_deleted", 0);

        // 按计划顺序升序排列（用户内计划顺序）
        queryWrapper.orderByAsc("plan_order");

        // 3. 执行分页查询
        Page<FitnessPlanPO> poPage = this.page(page, queryWrapper);

        log.info("分页查询结果：总记录数={}, 总页数={}", poPage.getTotal(), poPage.getPages());

        // 4. 批量将 PO 转换为响应 DTO
        IPage<FitnessPlanListResponse.FitnessPlanItemResponse> iPageResult = poPage.convert(po -> {
            FitnessPlanListResponse.FitnessPlanItemResponse response = FitnessPlanListResponse.FitnessPlanItemResponse.builder()
                    .planId(po.getPlanId())
                    .planOrder(po.getPlanOrder())
                    .planName(po.getPlanName())
                    .planType(po.getPlanType())
                    .duration(po.getDuration())
                    .difficulty(po.getDifficulty())
                    .status(po.getStatus())
                    .checkInTimes(po.getCheckInTimes())
                    .startTime(po.getStartTime())
                    .endTime(po.getEndTime())
                    .createTime(po.getCreateTime())
                    .updateTime(po.getUpdateTime())
                    .build();

            // 5. 统计关联的健身动作数量
            if (po.getExerciseActionIds() != null && !po.getExerciseActionIds().trim().isEmpty()) {
                List<Long> actionIds = Arrays.stream(po.getExerciseActionIds().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty() && !"null".equals(s))
                        .map(Long::valueOf)
                        .collect(Collectors.toList());
                response.setExerciseActionCount(actionIds.size());
            } else {
                response.setExerciseActionCount(0);
            }

            // 6. 统计关联的饮食计划数量
            if (po.getDietPlanIds() != null && !po.getDietPlanIds().trim().isEmpty()) {
                List<Long> dietIds = Arrays.stream(po.getDietPlanIds().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty() && !"null".equals(s))
                        .map(Long::valueOf)
                        .collect(Collectors.toList());
                response.setDietPlanCount(dietIds.size());
            } else {
                response.setDietPlanCount(0);
            }

            return response;
        });

        // 7. 将 IPage 转换为 Page 返回
        Page<FitnessPlanListResponse.FitnessPlanItemResponse> responsePage = new Page<>(
                iPageResult.getCurrent(),
                iPageResult.getSize(),
                iPageResult.getTotal()
        );
        responsePage.setRecords(iPageResult.getRecords());
        responsePage.setPages(iPageResult.getPages());

        log.info("用户查询健身计划列表完成：userId={}, total={}, pages={}",
                userId, responsePage.getTotal(), responsePage.getPages());

        return responsePage;
    }

    /**
     * 用户健身计划打卡
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkIn(Long userId, Long planId) {
        log.info("=== 开始为用户 {} 健身计划 {} 打卡 ===", userId, planId);

        // 1. 查询健身计划
        FitnessPlanPO plan = getById(planId);
        if (plan == null) {
            throw new IllegalArgumentException("健身计划不存在");
        }

        // 2. 验证计划归属
        if (!plan.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权操作他人的健身计划");
        }

        // 3. 验证计划状态
        if (plan.getStatus() != PlanStatusEnum.ON_GOING) {
            throw new IllegalArgumentException("只有进行中的计划才能打卡");
        }

        // 4. 检查是否超时（超过计划结束时间）
        LocalDateTime now = LocalDateTime.now();
        if (plan.getEndTime() != null && now.isAfter(plan.getEndTime())) {
            throw new IllegalArgumentException("计划已超时，无法打卡");
        }

        // 5. 检查今天是否已打卡
        LocalDate today = now.toLocalDate();
        if (plan.getLastCheckinDate() != null && plan.getLastCheckinDate().equals(today)) {
            log.warn("用户 {} 今天已经为计划 {} 打过卡了", userId, planId);
            throw new IllegalArgumentException("今天已经打卡过了，明天再来吧");
        }

        // 6. 执行打卡：增加打卡次数
        plan.setCheckInTimes(plan.getCheckInTimes() != null ? plan.getCheckInTimes() + 1 : 1);
        plan.setLastCheckinDate(today);
        plan.setUpdateTime(now);

        // 7. 判断是否需要更新计划状态为已完成
        // 如果计划有结束时间，且当前时间已经接近或到达结束时间，可以设置为 COMPLETED
        // 这里根据业务需求，可以在打卡后检查是否应该标记为完成
        if (plan.getEndTime() != null && now.isAfter(plan.getEndTime())) {
            plan.setStatus(PlanStatusEnum.COMPLETED);
            log.info("计划 {} 已完成，更新状态为 COMPLETED", planId);
        }

        boolean success = updateById(plan);

        if (success) {
            log.info("健身计划打卡成功：planId={}, userId={}, 当前打卡次数={}",
                    planId, userId, plan.getCheckInTimes());
        } else {
            log.error("健身计划打卡失败：planId={}, userId={}", planId, userId);
        }

        return success;
    }
    /**
     * 更新健身计划
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePlan(Long currentUserId, boolean isAdmin, FitnessPlanUpdateRequest request) {
        log.info("=== 开始更新健身计划 ===");
        log.info("currentUserId: {}, isAdmin: {}, request: {}", currentUserId, isAdmin, request);

        // 1. 查询健身计划
        FitnessPlanPO plan = getById(request.getPlanId());
        if (plan == null) {
            throw new IllegalArgumentException("健身计划不存在");
        }

        log.info("查询到健身计划：planId={}, planOrder={}, userId={}, status={}",
                plan.getPlanId(), plan.getPlanOrder(), plan.getUserId(), plan.getStatus());

        // 2. 权限校验：非管理员只能更新自己的计划
        if (!isAdmin && !plan.getUserId().equals(currentUserId)) {
            log.error("权限校验失败：当前用户 ID={}, 计划用户 ID={}", currentUserId, plan.getUserId());
            throw new IllegalArgumentException("无权更新其他用户的健身计划");
        }

        // 3. 更新计划信息
        plan.setPlanName(request.getPlanName());
        plan.setPlanType(request.getPlanType());
        plan.setStatus(PlanStatusEnum.fromValue(request.getStatus()));
        plan.setDuration(request.getDuration());
        plan.setDifficulty(request.getDifficulty());

        // 4. 执行更新
        int updateCount = baseMapper.updateById(plan);

        log.info("健身计划更新完成：planId={}, updateCount={}", request.getPlanId(), updateCount);

        return updateCount > 0;
    }
    /**
     * 用户画像数据类
     */
    private static class UserProfile {
        private double bmr;
        private double tdee;
        private int targetCalories;

        public double getBmr() { return bmr; }
        public void setBmr(double bmr) { this.bmr = bmr; }
        public double getTdee() { return tdee; }
        public void setTdee(double tdee) { this.tdee = tdee; }
        public int getTargetCalories() { return targetCalories; }
        public void setTargetCalories(int targetCalories) { this.targetCalories = targetCalories; }
    }

    /**
     * 训练计划数据类
     */
    private static class TrainingPlan {
        private List<ExerciseActionPO> exerciseActions;
        private String exerciseActionIds;
        private String exerciseActionReps;
        private int trainingDaysPerWeek;

        public List<ExerciseActionPO> getExerciseActions() { return exerciseActions; }
        public void setExerciseActions(List<ExerciseActionPO> exerciseActions) { this.exerciseActions = exerciseActions; }
        public String getExerciseActionIds() { return exerciseActionIds; }
        public void setExerciseActionIds(String exerciseActionIds) { this.exerciseActionIds = exerciseActionIds; }
        public String getExerciseActionReps() { return exerciseActionReps; }
        public void setExerciseActionReps(String exerciseActionReps) { this.exerciseActionReps = exerciseActionReps; }
        public int getTrainingDaysPerWeek() { return trainingDaysPerWeek; }
        public void setTrainingDaysPerWeek(int trainingDaysPerWeek) { this.trainingDaysPerWeek = trainingDaysPerWeek; }
    }
}
