package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 健身动作创建请求 DTO
 * 用于接收前端传递的新增健身动作参数
 */
@Data
public class ExerciseActionCreateRequest {

    /**
     * 动作名称
     * 必填项，不能为空
     */
    @NotBlank(message = "动作名称不能为空")
    private String name;

    /**
     * 难度等级
     * 必填项，不能为空
     * 例如：1-初级，2-中级，3-高级
     */
    @NotNull(message = "难度等级不能为空")
    private Integer difficulty;

    /**
     * 目标肌群
     * 必填项，不能为空
     * 例如：胸肌、背肌、腿部、肩部等
     */
    @NotBlank(message = "目标肌群不能为空")
    private String targetMuscle;
}
