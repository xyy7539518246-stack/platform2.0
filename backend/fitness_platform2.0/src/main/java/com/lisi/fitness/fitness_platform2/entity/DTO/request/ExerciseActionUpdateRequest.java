package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 健身动作更新请求 DTO
 * 用于接收前端传递的更新健身动作参数
 */
@Data
public class ExerciseActionUpdateRequest {

    /**
     * 动作 ID
     * 必填项，用于标识要更新的健身动作
     */
    @NotNull(message = "动作 ID 不能为空")
    private Long actionId;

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

    /**
     * 辅助肌群
     * 选填项，运动时次要锻炼的肌群
     */
    private String secondaryMuscle;

    /**
     * 所需器械
     * 选填项，完成该动作需要的器械设备
     * 例如：哑铃、杠铃、拉力器等
     */
    private String equipment;

    /**
     * 每小时消耗卡路里
     * 选填项，进行该运动每小时大约消耗的热量
     */
    private Double caloriesPerHour;

    /**
     * 动作描述
     * 选填项，动作的详细说明和要领
     */
    private String description;

    /**
     * 演示图片 URL
     * 选填项，动作演示图片或 GIF 的网络地址
     */
    private String imageUrl;

    /**
     * 状态
     * 选填项，控制动作是否启用
     * 1-启用，0-禁用
     */
    private Integer status;
}
