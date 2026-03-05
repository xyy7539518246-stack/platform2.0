package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * 饮食计划创建请求对象
 * 用于接收前端传递的新增饮食计划的数据，包含必要的字段验证
 */
@Data
public class DietPlanCreateRequest {

    /**
     * 饮食计划名称
     * 例如："增肌期早餐"、"减脂期晚餐"等
     * 不能为空，必须提供有效的计划名称
     */
    @NotBlank(message = "饮食计划名称不能为空")
    private String dietName;

    /**
     * 食材/材料描述
     * 存储该计划所需的主要食材及用量，可为空
     */
    private String materials;

    /**
     * 热量（千卡）
     * 该饮食计划的总热量值，保留2位小数，可为空
     */
    private BigDecimal calorieKcal;

    /**
     * 关联用户ID
     * 用于标识该计划所属的用户，可为空（表示公共模板）
     */
    private Long userId;

    /**
     * 关联健身计划ID
     * 用于关联具体的健身计划，实现运动与饮食的联动，可为空
     */
    private Long fitnessPlanId;

    /**
     * 餐型
     * 标识该计划适用的餐次，如"早餐"、"午餐"等，可为空
     */
    private String mealType;
}