package com.lisi.fitness.fitness_platform2.controller;

import com.lisi.fitness.fitness_platform2.entity.DTO.request.ExerciseActionCreateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.ExerciseActionUpdateRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.ExerciseActionDetailResponse;
import com.lisi.fitness.fitness_platform2.entity.PO.ExerciseActionPO;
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
 * 锻炼动作控制器
 * 提供锻炼动作的增删改查功能接口
 */
@RestController
@RequestMapping("/exercise-action")
public class ExerciseActionController {

    @Autowired
    private ExerciseActionService exerciseActionService;

    @Autowired
    private ExerciseActionMapper exerciseActionMapper;

    /**
     * 新增锻炼动作
     * 将前端传递的请求数据转换为持久化对象，设置默认状态后保存到数据库
     * @param request 创建锻炼动作的请求对象，包含动作名称、描述、目标肌群等信息
     * @return 返回操作结果，success 表示创建成功
     */
    @PostMapping
    public Result<Boolean> create(@RequestBody @Validated ExerciseActionCreateRequest request) {
        ExerciseActionPO po = new ExerciseActionPO();
        BeanUtils.copyProperties(request, po);
        po.setStatus(1); // 默认启用
        boolean success = exerciseActionService.save(po);
        return Result.success(success);
    }

    /**
     * 修改锻炼动作
     * 根据请求中的 ID 更新已有的锻炼动作信息
     * @param request 更新锻炼动作的请求对象，必须包含要更新的动作 ID
     * @return 返回操作结果，success 表示更新成功
     */
    @PutMapping
    public Result<Boolean> update(@RequestBody @Validated ExerciseActionUpdateRequest request) {
        ExerciseActionPO po = new ExerciseActionPO();
        BeanUtils.copyProperties(request, po);
        boolean success = exerciseActionService.updateById(po);
        return Result.success(success);
    }

    /**
     * 根据 ID 查询单个锻炼动作详情
     * 从数据库获取指定 ID 的动作信息并转换为响应对象返回
     * @param id 锻炼动作的唯一标识 ID
     * @return 返回锻炼动作的详细信息，包括名称、描述、目标肌群、难度等级等
     */
    @GetMapping("/{id}")
    public Result<ExerciseActionDetailResponse> getById(@PathVariable Long id) {
        ExerciseActionPO po = exerciseActionService.getById(id);
        if (po == null) {
            return Result.fail("动作不存在");
        }
        ExerciseActionDetailResponse response = new ExerciseActionDetailResponse();
        BeanUtils.copyProperties(po, response);
        return Result.success(response);
    }

    /**
     * 查询所有锻炼动作列表
     * 获取系统中所有的锻炼动作信息并以列表形式返回
     * @return 返回所有锻炼动作的列表，每个动作包含完整的详细信息
     */
    @GetMapping("/list")
    public Result<List<ExerciseActionDetailResponse>> list() {
        List<ExerciseActionPO> poList = exerciseActionService.list();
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
     * 根据目标肌群查询锻炼动作
     * 支持按肌群筛选动作，方便用户针对性地查找训练动作
     * @param targetMuscle 目标肌群名称，如"胸部"、"背部"、"腿部"等
     * @return 返回指定肌群的所有锻炼动作列表
     */
    @GetMapping("/by-muscle")
    public Result<List<ExerciseActionDetailResponse>> getByTargetMuscle(@RequestParam String targetMuscle) {
        List<ExerciseActionPO> poList = exerciseActionMapper.selectByTargetMuscle(targetMuscle);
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
     * 删除锻炼动作
     * 根据 ID 从数据库中删除指定的锻炼动作记录
     * @param id 要删除的锻炼动作的唯一标识 ID
     * @return 返回操作结果，success 表示删除成功
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(exerciseActionService.removeById(id));
    }
}
