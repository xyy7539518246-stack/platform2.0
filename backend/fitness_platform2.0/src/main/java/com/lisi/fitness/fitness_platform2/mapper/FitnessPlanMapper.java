package com.lisi.fitness.fitness_platform2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lisi.fitness.fitness_platform2.entity.PO.FitnessPlanPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 健身计划 Mapper 接口
 */
@Mapper
public interface FitnessPlanMapper extends BaseMapper<FitnessPlanPO> {
}
