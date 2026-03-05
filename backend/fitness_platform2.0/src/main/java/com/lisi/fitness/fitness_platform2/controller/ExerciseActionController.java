package com.lisi.fitness.fitness_platform2.controller;

import com.lisi.fitness.fitness_platform2.entity.DTO.request.ExerciseActionCreateRequest;
import com.lisi.fitness.fitness_platform2.entity.PO.ExerciseActionPO;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.ExerciseActionUpdateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.ExerciseActionDetailResponse;
import com.lisi.fitness.fitness_platform2.mapper.ExerciseActionMapper;
import com.lisi.fitness.fitness_platform2.service.ExerciseActionService;
import com.lisi.fitness.fitness_platform2.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
     * 根据 ID 查询健身动作详情
     *
     * @param id 动作 ID
     * @return 动作详情响应对象
     */
    @GetMapping("/{id}")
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
     * 查询所有健身动作列表
     *
     * @return 健身动作列表
     */
    @GetMapping("/list")
    public Result<List<ExerciseActionDetailResponse>> list() {
        // 查询所有动作
        List<ExerciseActionPO> poList = exerciseActionService.list();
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
     * 删除健身动作
     *
     * @param id 动作 ID
     * @return 操作结果（true-成功，false-失败）
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        // 调用服务层删除
        return Result.success(exerciseActionService.removeById(id));
    }
}
