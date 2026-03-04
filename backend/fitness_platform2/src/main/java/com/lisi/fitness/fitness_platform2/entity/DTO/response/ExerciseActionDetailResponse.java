package com.lisi.fitness.fitness_platform2.entity.PO;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 健身动作持久化对象
 * 对应数据库表 t_exercise_action，用于存储健身动作信息
 */
@Data
@TableName("t_exercise_action")
public class ExerciseActionPO implements Serializable {

    // 序列化 ID，用于对象序列化和反序列化
    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     * 自增策略，由数据库自动生成
     */
    @TableId(type = IdType.AUTO)
    private Long actionId;

    /**
     * 动作名称
     * 健身动作的名称标识
     */
    private String name;

    /**
     * 难度等级
     * 1-初级，2-中级，3-高级
     */
    private Integer difficulty;

    /**
     * 目标肌群
     * 主要锻炼的肌肉部位
     */
    private String targetMuscle;

    /**
     * 辅助肌群
     * 次要锻炼的肌肉部位
     */
    private String secondaryMuscle;

    /**
     * 所需器械
     * 完成该动作需要的设备或工具
     */
    private String equipment;

    /**
     * 每小时消耗卡路里
     * 进行该运动每小时大约消耗的热量值
     */
    private Double caloriesPerHour;

    /**
     * 动作描述
     * 动作的详细说明和要领
     */
    private String description;

    /**
     * 演示图片 URL
     * 动作示范图片或视频的链接地址
     */
    private String imageUrl;

    /**
     * 状态
     * 1-启用，0-禁用
     */
    private Integer status;

    /**
     * 逻辑删除标记
     * 0-未删除，1-已删除
     */
    @TableLogic
    private Integer isDeleted;

    /**
     * 创建时间
     * 记录首次插入数据库的时间，自动填充
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     * 记录最后一次更新的时间，插入和更新时自动填充
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
