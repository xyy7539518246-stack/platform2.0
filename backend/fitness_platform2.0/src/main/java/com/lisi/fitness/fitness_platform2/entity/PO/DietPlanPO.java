package com.lisi.fitness.fitness_platform2.entity.PO;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 饮食计划持久化对象
 * 对应数据库表 diet_plan，用于映射和存储饮食计划的数据库记录
 * 实现 Serializable 接口以支持序列化传输
 */
@Data
@TableName("diet_plan")
public class DietPlanPO implements Serializable {

    /**
     * 序列化版本 UID
     * 用于在序列化过程中保持版本兼容性
     */
    private static final long serialVersionUID = 1L;

    /**
     * 饮食计划 ID（主键）
     * 使用 MyBatis-Plus 的自动增长策略，由数据库自动生成
     * 对应数据库字段：diet_id
     */
    @TableId(value = "diet_id", type = IdType.AUTO)
    private Long dietId;

    /**
     * 饮食计划名称
     * 例如："增肌期早餐"、"减脂期晚餐"等
     * 对应数据库字段：diet_name
     */
    @TableField("diet_name")
    private String dietName;

    /**
     * 食材/材料描述
     * 存储该计划所需的主要食材及用量
     * 对应数据库字段：materials
     */
    @TableField("materials")
    private String materials;

    /**
     * 热量（千卡）
     * 该饮食计划的总热量值，保留 2 位小数
     * 对应数据库字段：calorie_kcal
     */
    @TableField("calorie_kcal")
    private BigDecimal calorieKcal;

    /**
     * 关联健身计划 ID
     * 用于关联具体的健身计划，实现运动与饮食的联动
     * 对应数据库字段：fitness_plan_id
     */
    @TableField("fitness_plan_id")
    private Long fitnessPlanId;

    /**
     * 餐型
     * 标识该计划适用的餐次，如"早餐"、"午餐"、"晚餐"、"加餐"
     * 对应数据库字段：meal_type
     */
    @TableField("meal_type")
    private String mealType;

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
     * 自动填充该计划首次添加到数据库的时间
     * 使用 MetaObjectHandler 进行自动填充
     * 对应数据库字段：create_time
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 记录最后更新时间
     * 自动填充该计划记录最后一次被修改的时间
     * 每次插入或更新操作时自动维护
     * 对应数据库字段：update_time
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
