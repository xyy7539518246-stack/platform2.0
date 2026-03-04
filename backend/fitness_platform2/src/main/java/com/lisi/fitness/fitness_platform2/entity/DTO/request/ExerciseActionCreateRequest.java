package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 锻炼动作创建请求对象
 * 用于接收前端传递的新增锻炼动作的数据，包含必要的字段验证
 */
@Data
public class ExerciseActionCreateRequest {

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
     * 不能为空，必须指定目标肌群以便分类和查询
     */
    @NotBlank(message = "目标肌群不能为空")
    private String targetMuscle;
}
