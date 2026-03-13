package com.lisi.fitness.fitness_platform2.entity.PO;

import com.baomidou.mybatisplus.annotation.*;
import com.lisi.fitness.fitness_platform2.constant.enums.PlanStatusEnum;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 健身计划持久化对象
 * 对应数据库表 fitness_plan，用于映射和存储健身计划的数据库记录
 * 实现 Serializable 接口以支持序列化传输
 */
@Data
@TableName("fitness_plan")
public class FitnessPlanPO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 计划主键 ID
     * 使用 MyBatis-Plus 的自动增长策略，由数据库自动生成
     * 对应数据库字段：plan_id（主键，自增）
     */
    @TableId(type = IdType.AUTO)
    private Long planId;

    /**
     * 归属用户 ID
     * 关联 sys_user 表的 user_id，表示该计划属于哪个用户
     * 对应数据库字段：user_id
     */
    private Long userId;

    /**
     * 用户内计划顺序
     * 用户在创建多个计划时的排序序号，从 1 开始
     * 默认值为 1
     * 对应数据库字段：plan_order
     */
    private Integer planOrder;

    /**
     * 计划名称
     * 描述计划的名称，如"增肌计划 - 第 1 号"
     * 对应数据库字段：plan_name
     */
    private String planName;

    /**
     * 计划类型
     * 描述计划的类型，如"减脂计划"、"增肌计划"等
     * 对应数据库字段：plan_type
     */
    private String planType;

    /**
     * 计划周期（周）
     * 描述计划的执行周期，单位为周
     * 默认值为 1
     * 对应数据库字段：duration
     */
    private Integer duration;

    /**
     * 难度等级
     * 1-初级，2-中级，3-高级
     * 默认值为 1
     * 对应数据库字段：difficulty
     */
    private Integer difficulty;

    /**
     * 计划开始时间
     * 健身计划的开始执行时间
     * 对应数据库字段：start_time
     */
    private LocalDateTime startTime;

    /**
     * 计划结束时间
     * 健身计划的预计完成时间
     * 对应数据库字段：end_time
     */
    private LocalDateTime endTime;

    /**
     * 计划状态
     * 使用枚举类型：ON_GOING(进行中)/COMPLETED(已完成)/CANCELED(已取消)
     * 默认值为 ON_GOING
     * 对应数据库字段：status
     */
    private PlanStatusEnum status;

    /**
     * 打卡次数
     * 用户对该计划的打卡次数，一天仅允许一次
     * 默认值为 0
     * 对应数据库字段：check_in_times
     */
    private Integer checkInTimes;

    /**
     * 最后打卡日期
     * 记录用户最后一次打卡的日期，用于判断当天是否已打卡
     * 对应数据库字段：last_checkin_date
     */
    private LocalDate lastCheckinDate;

    /**
     * 关联健身动作 ID 列表
     * 存储多个健身动作 ID，用逗号分隔（如："1,2,3,4,5"）
     * 对应数据库字段：exercise_action_ids
     */
    private String exerciseActionIds;

    /**
     * 健身动作重复次数列表
     * 存储多个健身动作的重复次数，用逗号分隔（如："3,4,5,6,7"）
     * 对应数据库字段：exercise_action_reps
     */
    @TableField("exercise_action_reps")
    private String exerciseActionReps;
    /**
     * 关联饮食计划 ID 列表
     * 存储多个饮食计划 ID，用逗号分隔（如："1,2,3,4"）
     * 对应数据库字段：diet_plan_ids
     */
    private String dietPlanIds;

    /**
     * 创建人
     * 计划的创建者，可以是"system"（系统）或"algorithm"（算法）等
     * 默认值为"system"
     * 对应数据库字段：creator
     */
    private String creator;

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
     * 数据库默认值：CURRENT_TIMESTAMP
     * 对应数据库字段：create_time
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 记录最后更新时间
     * 自动填充该计划记录最后一次被修改的时间
     * 数据库默认值：CURRENT_TIMESTAMP on update CURRENT_TIMESTAMP
     * 对应数据库字段：update_time
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 乐观锁版本号
     * 用于实现乐观锁更新机制，防止并发更新冲突
     * 每次更新时版本号自动 +1
     * 对应数据库字段：version
     */
    @Version
    private Integer version;
}
