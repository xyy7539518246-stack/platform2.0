package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ExerciseActionUpdateRequest {

    @NotNull(message = "动作 ID 不能为空")
    private Long actionId;

    @NotBlank(message = "动作名称不能为空")
    private String name;

    @NotNull(message = "难度等级不能为空")
    private Integer difficulty;

    @NotBlank(message = "目标肌群不能为空")
    private String targetMuscle;

    private String secondaryMuscle;
    private String equipment;
    private Double caloriesPerHour;
    private String description;
    private String imageUrl;
    private Integer status;
}
