package com.lisi.fitness.fitness_platform2.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.ExerciseActionCreateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.ExerciseActionUpdateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.ExerciseActionDetailResponse;
import com.lisi.fitness.fitness_platform2.entity.PO.ExerciseActionPO;
import com.lisi.fitness.fitness_platform2.mapper.ExerciseActionMapper;
import com.lisi.fitness.fitness_platform2.service.ExerciseActionService;
import com.lisi.fitness.fitness_platform2.util.AuthUtil;
import com.lisi.fitness.fitness_platform2.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 健身动作管理控制器
 * 提供健身动作的增删改查功能
 * 所有接口路径：/exercise-action/*
 *
 * 安全说明：
 * - 所有接口都需要 JWT 认证
 * - 新增、修改、删除操作需要管理员权限
 * - 查询接口对所有已登录用户开放
 *
 * @author Fitness Platform Team
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/exercise-action")
public class ExerciseActionController {

    @Autowired
    private ExerciseActionService exerciseActionService;

    @Autowired
    private ExerciseActionMapper exerciseActionMapper;

    @Autowired
    private AuthUtil authUtil;

    /**
     * 新增健身动作
     * 将请求参数复制到实体对象并保存到数据库
     *
     * 请求方式：POST
     * 请求 URL：/exercise-action
     * 请求头：Content-Type: application/json, Authorization: Bearer {token}
     *
     * 请求体示例：
     * {
     *     "name": "哑铃卧推",
     *     "targetMuscle": "胸大肌",
     *     "difficulty": "中级",
     *     "secondaryMuscle": "肱三头肌",
     *     "equipment": "哑铃",
     *     "description": "平躺在卧推凳上，双手持哑铃，缓慢下放至胸部位置后推起"
     * }
     *
     * @param request 创建请求参数（包含动作名称、难度等级、目标肌群）
     * @param httpRequest HTTP 请求对象（用于获取认证信息）
     * @return 操作结果（true-成功，false-失败）
     */
    @PostMapping
    public Result<Boolean> create(@RequestBody @Validated ExerciseActionCreateRequest request, HttpServletRequest httpRequest) {
        // 【权限验证】检查是否为管理员
        String errorMessage = authUtil.validateAdminPermission(httpRequest);
        if (errorMessage != null) {
            return Result.fail(errorMessage);
        }

        // 创建新的动作实体
        ExerciseActionPO po = new ExerciseActionPO();
        // 将请求参数复制到实体对象
        BeanUtils.copyProperties(request, po);

        // =====================================================================
        // 【安全性修复】处理可选字段的 null 值，转换为空字符串，避免数据库插入失败
        // 当数据库字段定义为 NOT NULL 时，这些默认值可以防止 SQL 执行失败
        // 问题：前端可能不传可选字段，导致 PO 对象中为 null
        // 解决：统一转换为安全的默认值
        // =====================================================================
        if (po.getSecondaryMuscle() == null) {
            po.setSecondaryMuscle("");  // 辅助肌群：null → ""
        }
        if (po.getEquipment() == null) {
            po.setEquipment("");  // 所需器械：null → ""
        }
        if (po.getDescription() == null) {
            po.setDescription("");  // 动作描述：null → ""
        }
        if (po.getImageUrl() == null) {
            po.setImageUrl("");  // 图片 URL：null → ""
        }
        if (po.getCaloriesPerHour() == null) {
            po.setCaloriesPerHour(0.0);  // 卡路里：null → 0.0
        }

        // 设置默认状态为启用（1-启用，0-禁用）
        po.setStatus(1);
        // 调用服务层保存
        boolean success = exerciseActionService.save(po);
        return Result.success(success);
    }

    /**
     * 修改健身动作信息
     * 根据 ID 更新已有的健身动作
     *
     * 请求方式：PUT
     * 请求 URL：/exercise-action
     * 请求头：Authorization: Bearer {token}
     *
     * 请求体示例：
     * {
     *     "actionId": 1,
     *     "name": "哑铃卧推（已修改）",
     *     "difficulty": "高级"
     * }
     *
     * @param request 更新请求参数（包含动作 ID 及需要更新的字段）
     * @param httpRequest HTTP 请求对象（用于获取认证信息）
     * @return 操作结果（true-成功，false-失败）
     */
    @PutMapping
    public Result<Boolean> update(@RequestBody @Validated ExerciseActionUpdateRequest request, HttpServletRequest httpRequest) {
        // 【权限验证】检查是否为管理员
        String errorMessage = authUtil.validateAdminPermission(httpRequest);
        if (errorMessage != null) {
            return Result.fail(errorMessage);
        }

        // 创建动作实体用于更新
        ExerciseActionPO po = new ExerciseActionPO();
        // 将请求参数复制到实体对象
        BeanUtils.copyProperties(request, po);

        // =====================================================================
        // 【安全性修复】处理可选字段的 null 值，转换为空字符串，避免数据库更新失败
        // 保持与 create 方法一致的处理逻辑
        // 注意：update 操作中，如果前端明确传 null，也应该转换为默认值
        // =====================================================================
        if (po.getSecondaryMuscle() == null) {
            po.setSecondaryMuscle("");
        }
        if (po.getEquipment() == null) {
            po.setEquipment("");
        }
        if (po.getDescription() == null) {
            po.setDescription("");
        }
        if (po.getImageUrl() == null) {
            po.setImageUrl("");
        }
        if (po.getCaloriesPerHour() == null) {
            po.setCaloriesPerHour(0.0);
        }

        // 调用服务层更新（根据 ID）
        boolean success = exerciseActionService.updateById(po);
        return Result.success(success);
    }

    /**
     * 分页查询健身动作列表（替换原有无分页 list 接口）
     * 路径：/exercise-action/list
     *
     * 请求方式：GET
     * 请求 URL：/exercise-action/list?pageNum=1&pageSize=10&name=哑铃&targetMuscle=胸大肌
     * 请求头：Authorization: Bearer {token}
     *
     * @param pageNum 页码（默认第 1 页）
     * @param pageSize 每页条数（默认 10 条）
     * @param name 动作名称（可选，模糊查询）
     * @param targetMuscle 目标肌群（可选，精确查询）
     * @return 分页结果（包含总记录数、总页数、当前页数据列表）
     */
    // ... existing code ...

    @GetMapping("/list")
    public Result<IPage<ExerciseActionDetailResponse>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String targetMuscle,
            @RequestParam(required = false) Integer difficulty) {  // 新增：难度参数

        Page<ExerciseActionPO> page = new Page<>(pageNum, pageSize);

        QueryWrapper<ExerciseActionPO> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(name)) {
            queryWrapper.like("name", name);
        }
        if (StringUtils.hasText(targetMuscle)) {
            queryWrapper.eq("target_muscle", targetMuscle);
        }
        if (difficulty != null) {  // 新增：难度筛选条件
            queryWrapper.eq("difficulty", difficulty);
        }
        queryWrapper.orderByDesc("create_time");

        IPage<ExerciseActionPO> poPage = exerciseActionService.page(page, queryWrapper);

        IPage<ExerciseActionDetailResponse> responsePage = poPage.convert(po -> {
            ExerciseActionDetailResponse res = new ExerciseActionDetailResponse();
            BeanUtils.copyProperties(po, res);
            return res;
        });

        return Result.success(responsePage);
    }

    // ... existing code ...

    /**
     * 根据目标肌群查询健身动作
     *
     * 请求方式：GET
     * 请求 URL：/exercise-action/by-muscle?targetMuscle=胸大肌
     * 请求头：Authorization: Bearer {token}
     *
     * @param targetMuscle 目标肌群名称
     * @return 符合条件的健身动作列表
     */
    @GetMapping("/by-muscle")
    public Result<List<ExerciseActionDetailResponse>> getByTargetMuscle(@RequestParam String targetMuscle) {
        // 调用 Mapper 根据目标肌群查询（自定义 SQL，在 XML 中定义）
        List<ExerciseActionPO> poList = exerciseActionMapper.selectByTargetMuscle(targetMuscle);
        // 将 PO 列表转换为响应 DTO 列表
        List<ExerciseActionDetailResponse> responseList = poList.stream()
                .map(po -> {
                    ExerciseActionDetailResponse res = new ExerciseActionDetailResponse();
                    BeanUtils.copyProperties(po, res);
                    return res;
                })
                .collect(Collectors.toList());
        return Result.success(responseList);
    }

    // ======================== 【新增】按难度查询健身动作接口 ========================
    /**
     * 按照难度查询健身动作
     * <p>
     * 接口地址：/exercise-action/by-difficulty
     * 请求方式：GET
     * 功能描述：根据传入的难度参数（如：初级/中级/高级），查询数据库中所有符合该难度的健身动作列表
     * 权限说明：所有已登录用户均可访问（与项目中其他查询接口权限保持一致）
     *
     * @param difficulty 健身动作难度（字符串类型，如 "初级"、"中级"、"高级"），必填
     * @return 统一响应结果，包含符合条件的动作详情列表
     */
    @GetMapping("/by-difficulty")
    public Result<List<ExerciseActionDetailResponse>> getByDifficulty(
            @RequestParam(name = "difficulty", required = true) Integer difficulty
    ) {
        // 1. 构建查询条件（MyBatis-Plus 条件构造器）
        QueryWrapper<ExerciseActionPO> queryWrapper = new QueryWrapper<>();
        // 精确匹配难度字段（数据库字段名：difficulty）
        queryWrapper.eq("difficulty", difficulty);
        // 按创建时间倒序排列（最新创建的动作排在前面，提升用户体验）
        queryWrapper.orderByDesc("create_time");

        // 2. 执行查询（调用 Service 层的 list 方法，复用已有业务逻辑）
        List<ExerciseActionPO> poList = exerciseActionService.list(queryWrapper);

        // 3. PO 转 DTO（将持久化对象转换为前端需要的响应对象）
        // 使用 Stream 流进行批量转换，保持与项目中其他接口一致的转换风格
        List<ExerciseActionDetailResponse> responseList = poList.stream()
                .map(po -> {
                    ExerciseActionDetailResponse responseDTO = new ExerciseActionDetailResponse();
                    // 复制 PO 对象属性到 DTO 对象（Spring 工具类，简化属性拷贝）
                    BeanUtils.copyProperties(po, responseDTO);
                    return responseDTO;
                })
                .collect(Collectors.toList());

        // 4. 返回统一响应结果（使用项目封装的 Result 工具类）
        return Result.success(responseList);
    }
    // ======================== 【新增】接口结束 ========================

    /**
     * 根据 ID 查询健身动作详情
     * 注意：使用正则表达式 {id:\\d+} 限制只匹配数字，避免与其他路径（如/list）冲突
     *
     * 请求方式：GET
     * 请求 URL：/exercise-action/{id}
     * 例如：/exercise-action/1
     * 请求头：Authorization: Bearer {token}
     *
     * @param id 动作 ID（必须为数字）
     * @return 动作详情响应对象
     */
    @GetMapping("/{id:\\d+}")
    public Result<ExerciseActionDetailResponse> getById(@PathVariable Long id) {
        // 从数据库查询动作信息
        ExerciseActionPO po = exerciseActionService.getById(id);
        if (po == null) {
            return Result.fail("动作不存在");
        }
        // 将 PO 转换为响应 DTO
        ExerciseActionDetailResponse response = new ExerciseActionDetailResponse();
        BeanUtils.copyProperties(po, response);
        return Result.success(response);
    }

    /**
     * 删除健身动作
     * =====================================================================
     * 【安全性修复】
     * 已移除 POST 代理删除接口，统一使用 DELETE 方法
     * 修复原因：
     * 1. CSRF 攻击风险：攻击者可伪造 POST 请求删除任意数据
     * 2. 越权操作风险：没有二次确认，误操作风险高
     * 安全建议：
     * 1. 前端必须在请求头中携带认证 Token（如 JWT）
     * 2. 如果启用了 Spring Security，会自动进行 CSRF 防护
     * 3. 建议在后端添加权限校验（如@PreAuthorize）
     * 4. 重要操作建议记录审计日志
     * =====================================================================
     * 注意：使用正则表达式 {id:\\d+} 限制只匹配数字，避免与其他路径冲突
     *
     * 请求方式：DELETE
     * 请求 URL：/exercise-action/{id}
     * 例如：/exercise-action/1
     * 请求头：Authorization: Bearer {token}
     *
     * @param id 动作 ID（必须为数字）
     * @param httpRequest HTTP 请求对象（用于获取认证信息）
     * @return 操作结果（true-成功，false-失败）
     */
    @DeleteMapping("/{id:\\d+}")
    public Result<Boolean> delete(@PathVariable Long id, HttpServletRequest httpRequest) {
        // 【权限验证】检查是否为管理员
        String errorMessage = authUtil.validateAdminPermission(httpRequest);
        if (errorMessage != null) {
            return Result.fail(errorMessage);
        }

        // 调用服务层删除（逻辑删除，实际执行 UPDATE 修改 is_deleted 字段）
        // 物理删除：DELETE FROM exercise_action WHERE action_id = ?
        // 逻辑删除：UPDATE exercise_action SET is_deleted = 1 WHERE action_id = ?
        return Result.success(exerciseActionService.removeById(id));
    }
}