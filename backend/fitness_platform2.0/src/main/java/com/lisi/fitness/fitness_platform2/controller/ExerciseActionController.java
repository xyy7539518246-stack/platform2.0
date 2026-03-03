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

@RestController
@RequestMapping("/exercise-action")
public class ExerciseActionController {

    @Autowired
    private ExerciseActionService exerciseActionService;

    @Autowired
    private ExerciseActionMapper exerciseActionMapper;

    // 1. 新增动作：RequestDTO -> PO
    @PostMapping
    public Result<Boolean> create(@RequestBody @Validated ExerciseActionCreateRequest request) {
        ExerciseActionPO po = new ExerciseActionPO();
        BeanUtils.copyProperties(request, po);
        po.setStatus(1); // 默认启用
        boolean success = exerciseActionService.save(po);
        return Result.success(success);
    }

    // 2. 修改动作：RequestDTO -> PO
    @PutMapping
    public Result<Boolean> update(@RequestBody @Validated ExerciseActionUpdateRequest request) {
        ExerciseActionPO po = new ExerciseActionPO();
        BeanUtils.copyProperties(request, po);
        boolean success = exerciseActionService.updateById(po);
        return Result.success(success);
    }

    // 3. 查询单个动作：PO -> ResponseDTO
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

    // 4. 查询所有动作：List<PO> -> List<ResponseDTO>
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

    // 5. 根据目标肌群查询：直接调用 Mapper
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

    // 6. 删除动作
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(exerciseActionService.removeById(id));
    }
}
