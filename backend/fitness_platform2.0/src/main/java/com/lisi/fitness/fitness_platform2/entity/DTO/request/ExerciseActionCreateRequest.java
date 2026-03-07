package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 锻炼动作创建请求对象
 * 用于接收前端传递的新增锻炼动作的数据，包含必要的字段验证
 * 所有字段均与 ExerciseActionPO 实体类一一对应，保证数据流转一致性
 */
@Data
public class ExerciseActionCreateRequest {

    /**
     * 锻炼动作名称
     * 例如："深蹲"、"卧推"、"引体向上"等
     * 不能为空，必须提供有效的动作名称
     * 对应数据库字段：name
     */
    @NotBlank(message = "动作名称不能为空")
    private String name;

    /**
     * 动作难度等级
     * 用于标识该锻炼动作的难度级别，通常用数字表示
     * 例如：1-初级，2-中级，3-高级
     * 不能为空，必须指定难度等级
     * 对应数据库字段：difficulty
     */
    @NotNull(message = "难度等级不能为空")
    private Integer difficulty;

    /**
     * 目标肌群
     * 标识该锻炼动作主要训练的肌肉群
     * 例如："胸部"、"背部"、"腿部"、"肩部"、"手臂"、"核心"等
     * 不能为空，必须指定目标肌群以便分类和查询
     * 对应数据库字段：target_muscle
     */
    @NotBlank(message = "目标肌群不能为空")
    private String targetMuscle;

    /**
     * 辅助肌群（次要肌群）
     * 该动作在执行过程中辅助发力的肌肉群，可为空
     * 例如："肱三头肌"、"核心肌群"等
     * 若未传入，将在服务层自动设置为空字符串
     * 对应数据库字段：secondary_muscle
     */
    private String secondaryMuscle;

    /**
     * 所需器械
     * 完成该动作需要的健身器材，可为空
     * 例如："杠铃"、"哑铃"、"无器械"等
     * 若未传入，将在服务层自动设置为空字符串
     * 对应数据库字段：equipment
     */
    private String equipment;

    /**
     * 每小时消耗卡路里
     * 进行该动作时平均每小时消耗的热量值（单位：千卡 kcal），可为空
     * 例如：300.0、450.5 等
     * 若未传入，将在服务层自动设置为 0.0
     * 对应数据库字段：calories_per_hour
     */
    private Double caloriesPerHour;

    /**
     * 动作详细描述
     * 包含动作执行步骤、技术要点、注意事项等详细说明，可为空
     * 若未传入，将在服务层自动设置为空字符串
     * 对应数据库字段：description
     */
    private String description;

    /**
     * 演示图片 URL
     * 展示动作标准姿势的图片链接地址，可为空
     * 若未传入，将在服务层自动设置为空字符串
     * 对应数据库字段：image_url
     */
    private String imageUrl;
}