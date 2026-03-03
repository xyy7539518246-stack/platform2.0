package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ExerciseActionCreateRequest {
    @NotBlank(message = "动作名称不能为空")
    private String name;

    @NotNull(message = "难度等级不能为空")
    private Integer difficulty;

    @NotBlank(message = "目标肌群不能为空")
    private String targetMuscle;
}