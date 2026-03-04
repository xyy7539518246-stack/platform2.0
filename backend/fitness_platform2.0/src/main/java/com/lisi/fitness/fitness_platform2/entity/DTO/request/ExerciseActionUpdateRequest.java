package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 锻炼动作更新请求对象
 * 用于接收前端传递的修改锻炼动作的数据，包含必填字段和可选字段的验证
 */
@Data
public class ExerciseActionUpdateRequest {

    /**
     * 锻炼动作的唯一标识 ID
     * 用于指定要更新的数据库记录，必须提供
     * 例如：1001、1002 等自增主键
     */
    @NotNull(message = "动作 ID 不能为空")
    private Long actionId;

    /**
     * 锻炼动作名称
     * 例如："深蹲"、"卧推"、"引体向上"等
     * 不能为空，必须提供有效的动作名称
     */
    @NotBlank(message = "动作名称不能为空")
    private String name;

    /**
     * 动作难度等级
     * 用于标识该锻炼动作的难度级别，通常用数字表示
     * 例如：1-初级，2-中级，3-高级
     * 不能为空，必须指定难度等级
     */
    @NotNull(message = "难度等级不能为空")
    private Integer difficulty;

    /**
     * 目标肌群
     * 标识该锻炼动作主要训练的肌肉群
     * 例如："胸部"、"背部"、"腿部"、"肩部"、"手臂"、"核心"等
     * 不能为空，必须指定目标肌群
     */
    @NotBlank(message = "目标肌群不能为空")
    private String targetMuscle;

    /**
     * 次要肌群
     * 标识该锻炼动作辅助训练的肌肉群（可选）
     * 例如：卧推的次要肌群可能是"三头肌"和"三角肌前束"
     */
    private String secondaryMuscle;

    /**
     * 所需器械
     * 执行该动作需要的健身器材（可选）
     * 例如："杠铃"、"哑铃"、"拉力器"、"无器械"等
     */
    private String equipment;

    /**
     * 每小时消耗卡路里
     * 表示进行该锻炼动作每小时大约消耗的热量（可选）
     * 单位：千卡（kcal），例如：300.5
     */
    private Double caloriesPerHour;

    /**
     * 动作描述
     * 对该锻炼动作的详细说明，包括执行步骤、注意事项等（可选）
     * 例如："双脚与肩同宽站立，保持背部挺直，下蹲至大腿与地面平行..."
     */
    private String description;

    /**
     * 动作图片 URL
     * 展示该锻炼动作标准姿势的图片链接地址（可选）
     * 例如："https://example.com/images/squat.jpg"
     */
    private String imageUrl;

    /**
     * 状态标识
     * 控制该锻炼动作是否可用（可选）
     * 例如：1-启用，0-禁用
     */
    private Integer status;
}
