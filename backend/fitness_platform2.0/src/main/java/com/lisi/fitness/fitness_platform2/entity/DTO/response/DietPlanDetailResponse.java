package com.lisi.fitness.fitness_platform2.entity.DTO.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 饮食计划详情响应对象
 * 用于向前端返回饮食计划的完整信息，隐藏数据库内部字段（如逻辑删除标记）
 */
@Data
public class DietPlanDetailResponse {

    /**
     * 饮食计划 ID（主键）
     */
    private Long dietId;

    /**
     * 饮食计划名称
     */
    private String dietName;

    /**
     * 食材/材料描述
     */
    private String materials;

    /**
     * 热量（千卡）
     */
    private BigDecimal calorieKcal;

    /**
     * 关联健身计划 ID
     */
    private Long fitnessPlanId;

    /**
     * 餐型
     */
    private String mealType;

    /**
     * 记录创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createTime;

    /**
     * 记录最后更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime updateTime;
}
