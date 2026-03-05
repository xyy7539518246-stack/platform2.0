package com.lisi.fitness.fitness_platform2.entity.PO;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 锻炼动作持久化对象
 * 对应数据库表 t_exercise_action，用于映射和存储锻炼动作的数据库记录
 * 实现 Serializable 接口以支持序列化传输
 */
@Data
@TableName("t_exercise_action")
public class ExerciseActionPO implements Serializable {

    /**
     * 序列化版本 UID
     * 用于在序列化过程中保持版本兼容性
     */
    private static final long serialVersionUID = 1L;

    /**
     * 锻炼动作 ID（主键）
     * 使用 MyBatis-Plus 的自动增长策略，由数据库自动生成
     * 对应数据库字段：action_id（主键，自增）
     */
    @TableId(type = IdType.AUTO)
    private Long actionId;

    /**
     * 锻炼动作名称
     * 存储动作的标准名称，如"深蹲"、"卧推"等
     * 对应数据库字段：name
     */
    private String name;

    /**
     * 动作难度等级
     * 表示动作的难度级别，如 1-初级、2-中级、3-高级
     * 对应数据库字段：difficulty
     */
    private Integer difficulty;

    /**
     * 目标肌群（主要肌群）
     * 该动作主要训练的肌肉群，如"胸部"、"背部"、"腿部"等
     * 对应数据库字段：target_muscle
     */
    private String targetMuscle;

    /**
     * 辅助肌群（次要肌群）
     * 该动作在执行过程中辅助发力的肌肉群
     * 对应数据库字段：secondary_muscle
     */
    private String secondaryMuscle;

    /**
     * 所需器械
     * 完成该动作需要的健身器材，如"杠铃"、"哑铃"、"无器械"等
     * 对应数据库字段：equipment
     */
    private String equipment;

    /**
     * 每小时消耗卡路里
     * 进行该动作时平均每小时消耗的热量值（单位：千卡 kcal）
     * 对应数据库字段：calories_per_hour
     */
    private Double caloriesPerHour;

    /**
     * 动作详细描述
     * 包含动作执行步骤、技术要点、注意事项等详细说明
     * 对应数据库字段：description
     */
    private String description;

    /**
     * 演示图片 URL
     * 展示动作标准姿势的图片链接地址
     * 对应数据库字段：image_url
     */
    private String imageUrl;

    /**
     * 状态标识
     * 控制动作的可用状态：1-启用（正常显示），0-禁用（不展示）
     * 对应数据库字段：status
     */
    private Integer status;

    /**
     * 逻辑删除标记
     * 使用 MyBatis-Plus 的逻辑删除功能
     * 0-未删除，1-已删除（实际数据仍保留在数据库中）
     * 对应数据库字段：is_deleted
     */
    @TableLogic
    private Integer isDeleted;

    /**
     * 记录创建时间
     * 自动填充该动作首次添加到数据库的时间
     * 使用 MyMetaObjectHandler 进行自动填充
     * 对应数据库字段：create_time
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 记录最后更新时间
     * 自动填充该动作记录最后一次被修改的时间
     * 每次插入或更新操作时自动维护
     * 对应数据库字段：update_time
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
