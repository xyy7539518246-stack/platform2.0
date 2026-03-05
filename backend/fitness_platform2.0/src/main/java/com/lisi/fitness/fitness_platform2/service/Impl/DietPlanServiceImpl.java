package com.lisi.fitness.fitness_platform2.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lisi.fitness.fitness_platform2.entity.PO.DietPlanPO;
import com.lisi.fitness.fitness_platform2.mapper.DietPlanMapper;
import com.lisi.fitness.fitness_platform2.service.DietPlanService;
import org.springframework.stereotype.Service;

/**
 * 饮食计划业务逻辑层实现类
 * 继承ServiceImpl，关联Mapper和PO，实现业务逻辑
 */
@Service
public class DietPlanServiceImpl extends ServiceImpl<DietPlanMapper, DietPlanPO> implements DietPlanService {
}