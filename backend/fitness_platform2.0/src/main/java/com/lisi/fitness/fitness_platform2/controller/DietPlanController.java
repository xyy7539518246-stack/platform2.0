package com.lisi.fitness.fitness_platform2.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.DietPlanCreateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.DietPlanUpdateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.DietPlanDetailResponse;
import com.lisi.fitness.fitness_platform2.entity.PO.DietPlanPO;
import com.lisi.fitness.fitness_platform2.service.DietPlanService;
import com.lisi.fitness.fitness_platform2.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 饮食计划管理控制器
 * 提供饮食计划的增删改查及分页查询功能
 * 接口前缀：/diet-plan
 */
@RestController
@RequestMapping("/diet-plan")
public class DietPlanController {

    @Autowired
    private DietPlanService dietPlanService;

    /**
     * 新增饮食计划
     * 将前端传递的创建参数复制到实体对象并保存到数据库
     *
     * @param request 创建请求参数（包含计划名称、食材、热量等）
     * @return 操作结果（true-成功，false-失败）
     */
    @PostMapping
    public Result<Boolean> create(@RequestBody @Validated DietPlanCreateRequest request) {
        DietPlanPO po = new DietPlanPO();
        // 将请求DTO属性复制到持久化对象
        BeanUtils.copyProperties(request, po);
        // 执行保存操作
        boolean success = dietPlanService.save(po);
        return Result.success(success);
    }

    /**
     * 修改饮食计划信息
     * 根据计划ID更新已有的饮食计划记录
     *
     * @param request 更新请求参数（包含计划ID及需要更新的字段）
     * @return 操作结果（true-成功，false-失败）
     */
    @PutMapping
    public Result<Boolean> update(@RequestBody @Validated DietPlanUpdateRequest request) {
        DietPlanPO po = new DietPlanPO();
        // 将请求DTO属性复制到持久化对象
        BeanUtils.copyProperties(request, po);
        // 执行更新操作（根据ID）
        boolean success = dietPlanService.updateById(po);
        return Result.success(success);
    }

    /**
     * 根据ID查询饮食计划详情
     *
     * @param id 饮食计划ID
     * @return 饮食计划详情响应对象
     */
    @GetMapping("/{id}")
    public Result<DietPlanDetailResponse> getById(@PathVariable Long id) {
        // 从数据库查询计划信息
        DietPlanPO po = dietPlanService.getById(id);
        if (po == null) {
            return Result.fail("饮食计划不存在");
        }
        // 将PO转换为响应DTO
        DietPlanDetailResponse response = new DietPlanDetailResponse();
        BeanUtils.copyProperties(po, response);
        return Result.success(response);
    }

    /**
     * 分页查询饮食计划列表
     * 支持按计划名称、餐型、用户ID进行条件筛选
     *
     * @param pageNum  页码，默认值为1
     * @param pageSize 每页条数，默认值为10
     * @param dietName 计划名称（可选，支持模糊查询）
     * @param mealType 餐型（可选，精确匹配）
     * @param userId   用户ID（可选，精确匹配）
     * @return 分页结果集
     */
    @GetMapping("/list")
    public Result<IPage<DietPlanDetailResponse>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String dietName,
            @RequestParam(required = false) String mealType,
            @RequestParam(required = false) Long userId) {

        // 1. 构建分页对象
        Page<DietPlanPO> page = new Page<>(pageNum, pageSize);

        // 2. 构建动态查询条件
        QueryWrapper<DietPlanPO> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(dietName)) {
            queryWrapper.like("diet_name", dietName); // 名称模糊查询
        }
        if (StringUtils.hasText(mealType)) {
            queryWrapper.eq("meal_type", mealType); // 餐型精确查询
        }
        if (userId != null) {
            queryWrapper.eq("user_id", userId); // 用户ID精确查询
        }
        queryWrapper.orderByDesc("create_time"); // 按创建时间倒序排列

        // 3. 执行分页查询
        IPage<DietPlanPO> poPage = dietPlanService.page(page, queryWrapper);

        // 4. 批量将PO转换为响应DTO
        IPage<DietPlanDetailResponse> responsePage = poPage.convert(po -> {
            DietPlanDetailResponse res = new DietPlanDetailResponse();
            BeanUtils.copyProperties(po, res);
            return res;
        });

        return Result.success(responsePage);
    }

    /**
     * 删除饮食计划
     * 基于MyBatis-Plus逻辑删除，实际执行UPDATE操作修改is_deleted字段
     *
     * @param id 饮食计划ID
     * @return 操作结果（true-成功，false-失败）
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(dietPlanService.removeById(id));
    }
}