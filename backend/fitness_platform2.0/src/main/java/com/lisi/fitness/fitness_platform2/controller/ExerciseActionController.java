package com.lisi.fitness.fitness_platform2.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.ExerciseActionCreateRequest;
import com.lisi.fitness.fitness_platform2.entity.PO.ExerciseActionPO;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.ExerciseActionUpdateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.ExerciseActionDetailResponse;
import com.lisi.fitness.fitness_platform2.mapper.ExerciseActionMapper;
import com.lisi.fitness.fitness_platform2.service.ExerciseActionService;
import com.lisi.fitness.fitness_platform2.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 健身动作管理控制器
 * 提供健身动作的增删改查功能
 */
@RestController
@RequestMapping("/exercise-action")
public class ExerciseActionController {

    @Autowired
    private ExerciseActionService exerciseActionService;

    @Autowired
    private ExerciseActionMapper exerciseActionMapper;

    /**
     * 新增健身动作
     * 将请求参数复制到实体对象并保存到数据库
     *
     * @param request 创建请求参数（包含动作名称、难度等级、目标肌群）
     * @return 操作结果（true-成功，false-失败）
     */
    @PostMapping
    public Result<Boolean> create(@RequestBody @Validated ExerciseActionCreateRequest request) {
        // 创建新的动作实体
        ExerciseActionPO po = new ExerciseActionPO();
        // 将请求参数复制到实体对象
        BeanUtils.copyProperties(request, po);
        // 设置默认状态为启用
        po.setStatus(1);
        // 调用服务层保存
        boolean success = exerciseActionService.save(po);
        return Result.success(success);
    }

    /**
     * 修改健身动作信息
     * 根据 ID 更新已有的健身动作
     *
     * @param request 更新请求参数（包含动作 ID 及需要更新的字段）
     * @return 操作结果（true-成功，false-失败）
     */
    @PutMapping
    public Result<Boolean> update(@RequestBody @Validated ExerciseActionUpdateRequest request) {
        // 创建动作实体用于更新
        ExerciseActionPO po = new ExerciseActionPO();
        // 将请求参数复制到实体对象
        BeanUtils.copyProperties(request, po);
        // 调用服务层更新
        boolean success = exerciseActionService.updateById(po);
        return Result.success(success);
    }

    /**
     * 分页查询健身动作列表（替换原有无分页 list 接口）
     * 路径：/exercise-action/list
     *
     * @param pageNum 页码（默认第 1 页）
     * @param pageSize 每页条数（默认 10 条）
     * @param name 动作名称（可选，模糊查询）
     * @param targetMuscle 目标肌群（可选，精确查询）
     * @return 分页结果（包含总记录数、总页数、当前页数据列表）
     */
    @GetMapping("/list")
    public Result<IPage<ExerciseActionDetailResponse>> list(
            // 分页参数，设置默认值，前端不传也能正常查询
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            // 保留原有可选查询条件
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String targetMuscle) {

        // 1. 构建分页对象
        Page<ExerciseActionPO> page = new Page<>(pageNum, pageSize);

        // 2. 构建查询条件（保持原有业务逻辑）
        QueryWrapper<ExerciseActionPO> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(name)) {
            queryWrapper.like("name", name);
        }
        if (StringUtils.hasText(targetMuscle)) {
            queryWrapper.eq("target_muscle", targetMuscle);
        }
        queryWrapper.orderByDesc("create_time");

        // 3. 执行分页查询（替换原有 list() 方法）
        IPage<ExerciseActionPO> poPage = exerciseActionService.page(page, queryWrapper);

        // 4. PO 转 DTO（保持原有转换逻辑）
        IPage<ExerciseActionDetailResponse> responsePage = poPage.convert(po -> {
            ExerciseActionDetailResponse res = new ExerciseActionDetailResponse();
            BeanUtils.copyProperties(po, res);
            return res;
        });

        return Result.success(responsePage);
    }

    /**
     * 根据目标肌群查询健身动作
     *
     * @param targetMuscle 目标肌群名称
     * @return 符合条件的健身动作列表
     */
    @GetMapping("/by-muscle")
    public Result<List<ExerciseActionDetailResponse>> getByTargetMuscle(@RequestParam String targetMuscle) {
        // 调用 Mapper 根据目标肌群查询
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

    /**
     * 根据 ID 查询健身动作详情
     * 注意：使用正则表达式 {id:\\d+} 限制只匹配数字，避免与其他路径（如/list）冲突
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
     * 删除健身动作（POST 方式，兼容不支持 DELETE 方法的客户端）
     *
     * @param id 动作 ID
     * @return 操作结果（true-成功，false-失败）
     */
    @PostMapping("/delete/{id:\\d+}")
    public Result<Boolean> deleteByPost(@PathVariable Long id) {
        // 调用服务层删除
        return Result.success(exerciseActionService.removeById(id));
    }

    /**
     * 删除健身动作
     * 注意：使用正则表达式 {id:\\d+} 限制只匹配数字，避免与其他路径冲突
     *
     * @param id 动作 ID（必须为数字）
     * @return 操作结果（true-成功，false-失败）
     */
    @DeleteMapping("/{id:\\d+}")
    public Result<Boolean> delete(@PathVariable Long id) {
        // 调用服务层删除
        return Result.success(exerciseActionService.removeById(id));
    }
}
