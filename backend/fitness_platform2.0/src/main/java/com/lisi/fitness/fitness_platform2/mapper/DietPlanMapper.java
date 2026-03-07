package com.lisi.fitness.fitness_platform2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lisi.fitness.fitness_platform2.entity.PO.DietPlanPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 饮食计划数据访问层
 * 继承MyBatis-Plus的BaseMapper，获得通用的CRUD操作能力
 */
@Mapper
public interface DietPlanMapper extends BaseMapper<DietPlanPO> {
}