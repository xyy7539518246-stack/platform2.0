package com.lisi.fitness.fitness_platform2.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.DietPlanCreateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.DietPlanUpdateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.DietPlanDetailResponse;
import com.lisi.fitness.fitness_platform2.entity.PO.DietPlanPO;
import com.lisi.fitness.fitness_platform2.service.DietPlanService;
import com.lisi.fitness.fitness_platform2.util.AuthUtil;
import com.lisi.fitness.fitness_platform2.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 饮食计划控制器
 * 处理饮食计划的增删改查请求
 *
 * 注意：在 QueryWrapper 中使用数据库字段名（下划线命名），而不是实体类属性名（驼峰命名）
 *
 * 安全说明：
 * - 所有接口都需要 JWT 认证
 * - 新增、修改、删除操作需要管理员权限
 * - 查询接口对所有已登录用户开放
 */
@Controller
@RequestMapping("/diet-plan")
@ResponseBody
public class DietPlanController {

    @Resource
    private DietPlanService dietPlanService;

    @Resource
    private AuthUtil authUtil;

    /**
     * 新增饮食计划
     * 将前端传递的创建参数复制到实体对象并保存到数据库
     * 请求方式：POST
     * 请求 URL：/diet-plan
     * 请求头：Content-Type: application/json, Authorization: Bearer {token}
     *
     * 请求体示例：
     * {
     *     "dietName": "增肌期早餐",
     *     "materials": "鸡蛋 2 个、牛奶 250ml、燕麦片 50g",
     *     "calorieKcal": 450.50,
     *     "fitnessPlanId": 1,
     *     "mealType": "早餐"
     * }
     *
     * @param request 创建请求参数（包含计划名称、食材、热量等）
     *                dietName - 必填，饮食计划名称
     *                materials - 可选，食材描述
     *                calorieKcal - 可选，热量值（千卡）
     *                fitnessPlanId - 可选，关联健身计划 ID
     *                mealType - 可选，餐型（早餐/午餐/晚餐/加餐）
     * @param httpRequest HTTP 请求对象（用于获取认证信息）
     * @return 操作结果（true-成功，false-失败）
     *         成功返回：{"code": 200, "message": "success", "data": true}
     *         失败返回：{"code": 500, "message": "错误信息", "data": null}
     *         未授权返回：{"code": 500, "message": "权限不足，只有管理员才能执行此操作", "data": null}
     */
    @PostMapping
    public Result<Boolean> create(@RequestBody @Validated DietPlanCreateRequest request, HttpServletRequest httpRequest) {
        // 【权限验证】检查是否为管理员
        String errorMessage = authUtil.validateAdminPermission(httpRequest);
        if (errorMessage != null) {
            return Result.fail(errorMessage);
        }

        // 创建新的饮食计划实体对象
        DietPlanPO po = new DietPlanPO();

        // 将请求 DTO 中的属性复制到持久化对象中
        // BeanUtils 会自动匹配相同名称的属性进行复制
        BeanUtils.copyProperties(request, po);

        // 调用业务逻辑层的 save 方法保存到数据库
        boolean success = dietPlanService.save(po);

        // 返回统一的结果封装
        return Result.success(success);
    }

    /**
     * 修改饮食计划信息
     * 根据计划 ID 更新已有的饮食计划记录
     *
     * 请求方式：PUT
     * 请求 URL：/diet-plan
     * 请求头：Authorization: Bearer {token}
     *
     * 请求体示例：
     * {
     *     "dietId": 1,
     *     "dietName": "减脂期早餐（已修改）",
     *     "materials": "全麦面包 2 片、鸡蛋 1 个、黑咖啡 1 杯"
     * }
     *
     * @param request 更新请求参数（包含计划 ID 及需要更新的字段）
     *                dietId - 必填，要更新的饮食计划 ID
     *                其他字段 - 可选，需要更新的字段
     * @param httpRequest HTTP 请求对象（用于获取认证信息）
     * @return 操作结果（true-成功，false-失败）
     */
    @PutMapping
    public Result<Boolean> update(@RequestBody @Validated DietPlanUpdateRequest request, HttpServletRequest httpRequest) {
        // 【权限验证】检查是否为管理员
        String errorMessage = authUtil.validateAdminPermission(httpRequest);
        if (errorMessage != null) {
            return Result.fail(errorMessage);
        }

        // 创建用于更新的饮食计划实体
        DietPlanPO po = new DietPlanPO();

        // 将请求 DTO 中的属性复制到持久化对象
        BeanUtils.copyProperties(request, po);

        // 调用业务逻辑层的 updateById 方法根据 ID 更新
        // MyBatis-Plus 会自动生成 UPDATE 语句，只更新非 null 字段
        boolean success = dietPlanService.updateById(po);

        return Result.success(success);
    }

    /**
     * 根据 ID 查询饮食计划详情
     *
     * 请求方式：GET
     * 请求 URL：/diet-plan/{id}
     * 例如：/diet-plan/1
     * 请求头：Authorization: Bearer {token}
     *
     * @param id 饮食计划 ID（路径参数）
     * @return 饮食计划详情响应对象
     *         成功返回：{"code": 200, "message": "success", "data": {...}}
     *         不存在返回：{"code": 500, "message": "饮食计划不存在", "data": null}
     */
    @GetMapping("/{id}")
    public Result<DietPlanDetailResponse> getById(@PathVariable Long id) {
        // 从数据库查询计划信息
        DietPlanPO po = dietPlanService.getById(id);

        // 判断是否找到记录
        if (po == null) {
            return Result.fail("饮食计划不存在");
        }

        // 将 PO 转换为响应 DTO
        DietPlanDetailResponse response = new DietPlanDetailResponse();
        BeanUtils.copyProperties(po, response);

        return Result.success(response);
    }

    /**
     * 分页查询饮食计划列表
     * 支持按计划名称、餐型、健身计划 ID 进行条件筛选
     *
     * 请求方式：GET
     * 请求 URL：/diet-plan/page?pageNum=1&pageSize=10&dietName=早餐&mealType=早餐&fitnessPlanId=1
     * 请求头：Authorization: Bearer {token}
     *
     * 参数说明：
     *   pageNum - 页码，默认第 1 页
     *   pageSize - 每页条数，默认 10 条
     *   dietName - 可选，计划名称模糊查询
     *   mealType - 可选，餐型精确查询
     *   fitnessPlanId - 可选，健身计划 ID 精确查询
     *
     * @param pageNum 页码，默认值为 1
     * @param pageSize 每页条数，默认值为 10
     * @param dietName 计划名称（可选，支持模糊查询）
     * @param mealType 餐型（可选，精确匹配）
     * @param fitnessPlanId   健身计划 ID（可选，精确匹配）
     * @return 分页结果集
     *         包含：total（总记录数）、pages（总页数）、records（当前页数据列表）
     */
    @GetMapping("/page")
    public Result<IPage<DietPlanDetailResponse>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String dietName,
            @RequestParam(required = false) String mealType,
            @RequestParam(required = false) Long fitnessPlanId) {

        // 1. 构建分页对象
        // MyBatis-Plus 的 Page 对象会自动处理分页逻辑
        Page<DietPlanPO> page = new Page<>(pageNum, pageSize);

        // 2. 构建动态查询条件
        // 重要提示：在 QueryWrapper 中使用数据库字段名（下划线命名），而不是实体类属性名
        QueryWrapper<DietPlanPO> queryWrapper = new QueryWrapper<>();

        // 如果提供了计划名称，添加模糊查询条件
        // 使用数据库字段名 "diet_name" 而不是实体类属性名 "dietName"
        if (StringUtils.hasText(dietName)) {
            queryWrapper.like("diet_name", dietName); // 例如：diet_name LIKE '%早餐%'
        }

        // 如果提供了餐型，添加精确查询条件
        // 使用数据库字段名 "meal_type" 而不是实体类属性名 "mealType"
        if (StringUtils.hasText(mealType)) {
            queryWrapper.eq("meal_type", mealType); // 例如：meal_type = '早餐'
        }

        // 如果提供了健身计划 ID，添加精确查询条件
        // 使用数据库字段名 "fitness_plan_id" 而不是实体类属性名 "fitnessPlanId"
        if (fitnessPlanId != null) {
            queryWrapper.eq("fitness_plan_id", fitnessPlanId); // 例如：fitness_plan_id = 1
        }

        // 按创建时间倒序排列，最新的计划排在前面
        // 使用数据库字段名 "create_time" 而不是实体类属性名 "createTime"
        queryWrapper.orderByDesc("create_time");

        // 3. 执行分页查询
        // MyBatis-Plus 会自动执行两条 SQL：
        // - SELECT COUNT(*) FROM diet_plan WHERE ... （查询总数）
        // - SELECT * FROM diet_plan WHERE ... LIMIT 0, 10（查询当前页数据）
        IPage<DietPlanPO> poPage = dietPlanService.page(page, queryWrapper);

        // 4. 批量将 PO 转换为响应 DTO
        // 使用 convert 方法和 Lambda 表达式进行对象转换
        IPage<DietPlanDetailResponse> responsePage = poPage.convert(po -> {
            DietPlanDetailResponse res = new DietPlanDetailResponse();
            BeanUtils.copyProperties(po, res);
            return res;
        });

        return Result.success(responsePage);
    }

    /**
     * 删除饮食计划
     * 基于 MyBatis-Plus 逻辑删除，实际执行 UPDATE 操作修改 is_deleted 字段
     *
     * 请求方式：DELETE
     * 请求 URL：/diet-plan/{id}
     * 例如：/diet-plan/1
     * 请求头：Authorization: Bearer {token}
     *
     * 安全性说明：
     * - 使用逻辑删除而非物理删除，数据仍保留在数据库中
     * - 需要管理员权限才能执行删除操作
     * - 建议记录操作日志
     *
     * @param id 饮食计划 ID
     * @param httpRequest HTTP 请求对象（用于获取认证信息）
     * @return 操作结果（true-成功，false-失败）
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id, HttpServletRequest httpRequest) {
        // 【权限验证】检查是否为管理员
        String errorMessage = authUtil.validateAdminPermission(httpRequest);
        if (errorMessage != null) {
            return Result.fail(errorMessage);
        }

        // 调用业务逻辑层的 removeById 方法
        // 由于配置了逻辑删除，实际执行的是：
        // UPDATE diet_plan SET is_deleted = 1 WHERE diet_id = ?
        return Result.success(dietPlanService.removeById(id));
    }
}
